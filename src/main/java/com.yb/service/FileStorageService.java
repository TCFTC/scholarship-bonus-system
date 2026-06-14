package com.yb.service;

import com.yb.config.MinioProperties;
import io.minio.*;
import io.minio.errors.ErrorResponseException;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 统一文件存储：优先 MinIO，未启用时使用本地目录 {@code app.upload-path}
 */
@Service
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);

    @Autowired
    private MinioProperties minioProperties;

    @Autowired(required = false)
    private MinioClient minioClient;

    @Value("${app.upload-path:./upload}")
    private String uploadPath;

    public boolean isMinioEnabled() {
        return minioProperties.isEnabled() && minioClient != null;
    }

    private File getLocalDir() {
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    private void validateFileName(String fileName) {
        if (fileName == null || fileName.isEmpty() || fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            throw new IllegalArgumentException("非法文件名");
        }
    }

    /**
     * 将库中/前端保存的路径（upload/xxx、完整 URL 等）规范为存储对象名
     */
    public String normalizeStorageKey(String storedPath) {
        if (storedPath == null) {
            return "";
        }
        String s = storedPath.trim();
        if (s.isEmpty()) {
            return s;
        }
        try {
            if (s.contains("%")) {
                s = URLDecoder.decode(s, StandardCharsets.UTF_8);
            }
        } catch (Exception ignored) {
        }
        int query = s.indexOf('?');
        if (query >= 0) {
            s = s.substring(0, query);
        }
        if (s.startsWith("http://") || s.startsWith("https://")) {
            int slash = s.lastIndexOf('/');
            s = slash >= 0 ? s.substring(slash + 1) : s;
        }
        int uploadIdx = s.lastIndexOf("upload/");
        if (uploadIdx >= 0) {
            s = s.substring(uploadIdx + 7);
        } else if (s.startsWith("upload/")) {
            s = s.substring(7);
        } else if (s.startsWith("/upload/")) {
            s = s.substring(8);
        }
        int slash = Math.max(s.lastIndexOf('/'), s.lastIndexOf('\\'));
        if (slash >= 0) {
            s = s.substring(slash + 1);
        }
        return s.trim();
    }

    public byte[] readBytesByStoredPath(String storedPath) throws IOException {
        String key = normalizeStorageKey(storedPath);
        if (key.isEmpty()) {
            throw new IllegalArgumentException("非法文件名");
        }
        try {
            return readBytes(key);
        } catch (IOException e) {
            File legacy = new File(getLocalDir(), key);
            if (!legacy.isFile()) {
                if (e instanceof FileNotFoundException) {
                    throw e;
                }
                throw new FileNotFoundException(key + " (" + e.getMessage() + ")");
            }
            byte[] data = FileUtils.readFileToByteArray(legacy);
            if (isMinioEnabled()) {
                try {
                    saveBytes(key, data);
                    log.info("[FileStorage] 已从本地回退并同步到 MinIO: {}", key);
                } catch (Exception ex) {
                    log.warn("[FileStorage] 同步到 MinIO 失败 {}: {}", key, ex.getMessage());
                }
            }
            return data;
        }
    }

    public boolean existsByStoredPath(String storedPath) {
        String key = normalizeStorageKey(storedPath);
        if (key.isEmpty()) {
            return false;
        }
        if (exists(key)) {
            return true;
        }
        return new File(getLocalDir(), key).isFile();
    }

    public void save(MultipartFile file, String fileName) throws IOException {
        validateFileName(fileName);
        if (isMinioEnabled()) {
            try (InputStream in = file.getInputStream()) {
                minioClient.putObject(PutObjectArgs.builder()
                        .bucket(minioProperties.getBucket())
                        .object(fileName)
                        .stream(in, file.getSize(), -1)
                        .contentType(file.getContentType() != null ? file.getContentType() : "application/octet-stream")
                        .build());
            } catch (Exception e) {
                throw new IOException("MinIO 上传失败: " + e.getMessage(), e);
            }
        } else {
            File dest = new File(getLocalDir(), fileName);
            file.transferTo(dest);
        }
    }

    public void saveBytes(String fileName, byte[] data) throws IOException {
        validateFileName(fileName);
        if (isMinioEnabled()) {
            try (InputStream in = new ByteArrayInputStream(data)) {
                minioClient.putObject(PutObjectArgs.builder()
                        .bucket(minioProperties.getBucket())
                        .object(fileName)
                        .stream(in, data.length, -1)
                        .contentType(guessContentType(fileName))
                        .build());
            } catch (Exception e) {
                throw new IOException("MinIO 写入失败: " + e.getMessage(), e);
            }
        } else {
            FileUtils.writeByteArrayToFile(new File(getLocalDir(), fileName), data);
        }
    }

    public void saveText(String fileName, String text) throws IOException {
        saveBytes(fileName, text.getBytes(StandardCharsets.UTF_8));
    }

    public byte[] readBytes(String fileName) throws IOException {
        validateFileName(fileName);
        if (isMinioEnabled()) {
            try (InputStream in = minioClient.getObject(GetObjectArgs.builder()
                    .bucket(minioProperties.getBucket())
                    .object(fileName)
                    .build())) {
                return IOUtils.toByteArray(in);
            } catch (ErrorResponseException e) {
                // 检查是否是文件不存在的错误
                if (e.getMessage() != null && (e.getMessage().contains("NoSuchKey") || e.getMessage().contains("404"))) {
                    throw new FileNotFoundException(fileName);
                }
                throw new IOException("MinIO 读取失败: " + e.getMessage(), e);
            } catch (Exception e) {
                throw new IOException("MinIO 读取失败: " + e.getMessage(), e);
            }
        }
        File file = new File(getLocalDir(), fileName);
        if (!file.exists()) {
            throw new FileNotFoundException(fileName);
        }
        return FileUtils.readFileToByteArray(file);
    }

    public String readText(String fileName) throws IOException {
        return new String(readBytes(fileName), StandardCharsets.UTF_8);
    }

    public boolean exists(String fileName) {
        validateFileName(fileName);
        if (isMinioEnabled()) {
            try {
                minioClient.statObject(StatObjectArgs.builder()
                        .bucket(minioProperties.getBucket())
                        .object(fileName)
                        .build());
                return true;
            } catch (Exception e) {
                return false;
            }
        }
        return new File(getLocalDir(), fileName).exists();
    }

    public void delete(String fileName) throws IOException {
        validateFileName(fileName);
        if (isMinioEnabled()) {
            try {
                minioClient.removeObject(RemoveObjectArgs.builder()
                        .bucket(minioProperties.getBucket())
                        .object(fileName)
                        .build());
            } catch (Exception e) {
                throw new IOException("MinIO 删除失败: " + e.getMessage(), e);
            }
        } else {
            File file = new File(getLocalDir(), fileName);
            if (file.exists() && !file.delete()) {
                throw new IOException("本地文件删除失败");
            }
        }
    }

    /**
     * 供百度 OCR 等需要本地路径的 API 使用：MinIO 模式下先下载到临时文件
     */
    public String resolveLocalPath(String fileName) throws IOException {
        fileName = normalizeStorageKey(fileName);
        validateFileName(fileName);
        if (!isMinioEnabled()) {
            File file = new File(getLocalDir(), fileName);
            if (!file.exists()) {
                throw new FileNotFoundException(fileName);
            }
            return file.getAbsolutePath();
        }
        Path temp = Files.createTempFile("minio-", "-" + fileName.replaceAll("[^a-zA-Z0-9._-]", "_"));
        Files.write(temp, readBytes(fileName));
        temp.toFile().deleteOnExit();
        return temp.toAbsolutePath().toString();
    }

    private String guessContentType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".pdf")) return "application/pdf";
        return "application/octet-stream";
    }

    /**
     * 启动时将 classpath 种子文件同步到存储（MinIO 或本地）
     */
    /**
     * 启用 MinIO 后，将本地 upload 目录已有文件迁移到桶（仅上传 MinIO 中不存在的对象）
     */
    @EventListener(ApplicationReadyEvent.class)
    public void migrateLocalToMinio() {
        if (!isMinioEnabled()) {
            return;
        }
        File localDir = new File(uploadPath);
        if (!localDir.isDirectory()) {
            return;
        }
        File[] files = localDir.listFiles();
        if (files == null) {
            return;
        }
        int migrated = 0;
        for (File file : files) {
            if (!file.isFile()) {
                continue;
            }
            String name = file.getName();
            try {
                if (!exists(name)) {
                    saveBytes(name, FileUtils.readFileToByteArray(file));
                    migrated++;
                }
            } catch (Exception e) {
                log.warn("[FileStorage] 迁移文件失败 {}: {}", name, e.getMessage());
            }
        }
        if (migrated > 0) {
            log.info("[FileStorage] 已从本地目录迁移 {} 个文件到 MinIO bucket={}", migrated, minioProperties.getBucket());
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    public void seedFromClasspath() {
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:static/upload/*");
            int count = 0;
            for (Resource resource : resources) {
                String filename = resource.getFilename();
                if (filename == null || exists(filename)) {
                    continue;
                }
                try (InputStream in = resource.getInputStream()) {
                    if (isMinioEnabled()) {
                        minioClient.putObject(PutObjectArgs.builder()
                                .bucket(minioProperties.getBucket())
                                .object(filename)
                                .stream(in, resource.contentLength(), -1)
                                .contentType(guessContentType(filename))
                                .build());
                    } else {
                        FileUtils.copyInputStreamToFile(in, new File(getLocalDir(), filename));
                    }
                    count++;
                }
            }
            log.info("[FileStorage] 种子文件同步 {} 个 -> {} ({})",
                    count,
                    isMinioEnabled() ? minioProperties.getBucket() : getLocalDir().getAbsolutePath(),
                    isMinioEnabled() ? "MinIO" : "local");
        } catch (Exception e) {
            log.warn("[FileStorage] 种子文件同步跳过: {}", e.getMessage());
        }
    }
}
