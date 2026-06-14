package com.yb.controller;

import com.yb.annotation.IgnoreAuth;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.entity.ConfigEntity;
import com.yb.entity.EIException;
import com.yb.service.ConfigService;
import com.yb.service.FileStorageService;
import com.yb.utils.EncryptUtil;
import com.yb.utils.R;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.net.URLEncoder;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Random;

/**
 * 上传文件映射表（存储后端：MinIO 或本地目录，由 minio.enabled 控制）
 */
@RestController
@RequestMapping("file")
public class FileController {

    @Autowired
    private ConfigService configService;

    @Autowired
    private FileStorageService fileStorageService;

    /**
     * 上传文件
     */
    @RequestMapping("/upload")
    @IgnoreAuth
    public R upload(@RequestParam("file") MultipartFile file, String type) {
        try {
            if (file.isEmpty()) {
                throw new EIException("上传文件不能为空");
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !originalFilename.contains(".")) {
                throw new EIException("文件名不合法");
            }
            originalFilename = URLDecoder.decode(originalFilename, StandardCharsets.UTF_8);
            String fileExt = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);

            String fileName;
            if (StringUtils.isNotBlank(type) && type.contains("_template")) {
                fileName = type + "." + fileExt;
                if (fileStorageService.exists(fileName)) {
                    fileStorageService.delete(fileName);
                }
            } else {
                fileName = System.currentTimeMillis() + "_" + new Random().nextInt(1000) + "." + fileExt;
            }

            fileStorageService.save(file, fileName);

            if (StringUtils.isNotBlank(type) && type.equals("1")) {
                ConfigEntity configEntity = configService.getOne(new QueryWrapper<ConfigEntity>().eq("name", "faceFile"));
                if (configEntity == null) {
                    configEntity = new ConfigEntity();
                    configEntity.setName("faceFile");
                }
                configEntity.setValue(fileName);
                configService.saveOrUpdate(configEntity);
            }

            return R.ok().put("file", fileName);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 下载文件
     */
    @IgnoreAuth
    @RequestMapping("/download")
    public ResponseEntity<byte[]> download(@RequestParam String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        try {
            String storageKey = fileStorageService.normalizeStorageKey(fileName);
            if (storageKey.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }

            byte[] fileBytes = fileStorageService.readBytesByStoredPath(fileName);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            String encoded = URLEncoder.encode(storageKey, StandardCharsets.UTF_8).replace("+", "%20");
            headers.add(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" + storageKey.replace("\"", "") + "\"; filename*=UTF-8''" + encoded);
            return new ResponseEntity<>(fileBytes, headers, HttpStatus.OK);
        } catch (FileNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 加密上传文件：支持任意文件（包括二进制）
     */
    @RequestMapping("/encrypt")
    @IgnoreAuth
    public R encrypt(@RequestParam String fileName, @RequestParam String type) {
        try {
            String storageKey = fileStorageService.normalizeStorageKey(fileName);
            if (!fileStorageService.existsByStoredPath(fileName)) {
                return R.error("非法文件路径或文件不存在");
            }

            String baseName = storageKey.substring(0, storageKey.lastIndexOf("."));
            String extension = storageKey.substring(storageKey.lastIndexOf("."));
            String encryptedFileName = baseName + "_encrypt" + extension;

            byte[] plainBytes = fileStorageService.readBytesByStoredPath(fileName);

            byte[] encryptedBytes;
            switch (type.toLowerCase()) {
                case "des":
                    encryptedBytes = EncryptUtil.desEncrypt(plainBytes);
                    break;
                case "aes":
                    encryptedBytes = EncryptUtil.aesEncrypt(plainBytes);
                    break;
                default:
                    return R.error("不支持的加密类型");
            }

            fileStorageService.saveText(encryptedFileName, Base64.getEncoder().encodeToString(encryptedBytes));
            return R.ok().put("file", encryptedFileName);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("加密失败：" + e.getMessage());
        }
    }

    /**
     * 解密文件并返回原始格式（支持非文本文件）
     */
    @RequestMapping("/decrypt")
    @IgnoreAuth
    public R decrypt(@RequestParam String fileName, @RequestParam String type) {
        if (fileName == null || fileName.isEmpty()) {
            return R.error("文件名不能为空");
        }

        if (!fileName.contains("_encrypt")) {
            return R.error("只能解密带有 '_encrypt' 标识的文件");
        }

        try {
            String storageKey = fileStorageService.normalizeStorageKey(fileName);
            if (!fileStorageService.existsByStoredPath(fileName)) {
                return R.error("文件不存在");
            }

            String encryptedBase64 = fileStorageService.readText(storageKey);
            byte[] cipherBytes = Base64.getDecoder().decode(encryptedBase64);

            byte[] decryptedBytes;
            switch (type.toLowerCase()) {
                case "des":
                    decryptedBytes = EncryptUtil.desDecrypt(cipherBytes);
                    break;
                case "aes":
                    decryptedBytes = EncryptUtil.aesDecrypt(cipherBytes);
                    break;
                default:
                    return R.error("不支持的解密类型");
            }

            String decryptedFileName = storageKey.replace("_encrypt", "");
            fileStorageService.saveBytes(decryptedFileName, decryptedBytes);
            return R.ok().put("file", decryptedFileName);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("文件解密失败：" + e.getMessage());
        }
    }
}
