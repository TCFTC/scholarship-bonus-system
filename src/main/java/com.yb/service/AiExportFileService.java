package com.yb.service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 智能助手导出文件的统一存储与下载路径
 */
@Service
public class AiExportFileService {

    public static final Set<String> ALLOWED_PREFIXES = Set.of(
            "transcript_", "application_", "disciplinary_", "project_", "class_top_", "warning_");

    @Autowired
    private FileStorageService fileStorageService;

    public Map<String, String> saveAndPackage(String storageKey, String displayFileName, Map<String, String> extra) {
        Map<String, String> result = new HashMap<>();
        if (extra != null) {
            result.putAll(extra);
        }
        result.put("storagePath", "upload/" + storageKey);
        result.put("fileName", displayFileName);
        result.put("storageKey", storageKey);
        result.put("downloadPath", "/springboot/upload/" + storageKey);
        result.put("downloadApiPath", buildDownloadApiPath(storageKey, displayFileName));
        return result;
    }

    public String buildDownloadApiPath(String storageKey, String displayFileName) {
        String key = normalizeExportKey(storageKey);
        String name = StringUtils.isNotBlank(displayFileName) ? displayFileName : key;
        return "/springboot/ai/export/download?file=" + key + "&name="
                + URLEncoder.encode(name, StandardCharsets.UTF_8);
    }

    public byte[] readExportBytes(String fileKey) throws IOException {
        String key = normalizeExportKey(fileKey);
        if (!fileStorageService.existsByStoredPath(key)) {
            throw new FileNotFoundException(key);
        }
        return fileStorageService.readBytesByStoredPath(key);
    }

    public String normalizeExportKey(String fileKey) {
        if (StringUtils.isBlank(fileKey)) {
            throw new IllegalArgumentException("缺少文件参数");
        }
        String key = fileStorageService.normalizeStorageKey(fileKey);
        boolean allowed = ALLOWED_PREFIXES.stream().anyMatch(key::startsWith);
        if (!allowed) {
            throw new IllegalArgumentException("非法的导出文件");
        }
        String lower = key.toLowerCase();
        if (!lower.endsWith(".xlsx") && !lower.endsWith(".pdf")) {
            throw new IllegalArgumentException("仅支持 xlsx 或 pdf 文件");
        }
        return key;
    }

    public static String contentType(String storageKey) {
        if (storageKey != null && storageKey.toLowerCase().endsWith(".pdf")) {
            return "application/pdf";
        }
        return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    }

    public static String sanitizeFileName(String name) {
        if (StringUtils.isBlank(name)) {
            return "导出";
        }
        return name.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
    }

    public void saveBytes(String storageKey, byte[] bytes) throws IOException {
        fileStorageService.saveBytes(storageKey, bytes);
    }
}
