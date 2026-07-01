package com.tool.web.controller.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/*
 * @Discription: 上传文件
 * @Author: bx.zhao
 * @Date: 2026/6/25 12:54
 */
@RestController
@RequestMapping("/api")
public class UploadImageController {

    // 从 application.yml 读取配置的上传根目录
    @Value("${file.upload.imgDir:}")
    private String uploadImgDir;

    // 从配置读取访问 URL 前缀（如 http://your-domain.com/images/）
    @Value("${file.access.imgPrefix:}")
    private String accessImgPrefix;

    /**
     * 上传图片文件到服务器指定目录
     * @param file  MultipartFile（前端传来的文件）
     * @param subDir 子目录（可选，如 "processed"），方便分类
     * @return 文件可访问的完整 URL
     * @throws IOException
     */
    @PostMapping("/uploadImg")
    public String uploadImage(MultipartFile file, String subDir) throws IOException {
        // 1. 检查文件是否为空
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        // 2. 构建存储目录（绝对路径）
        String baseDir = uploadImgDir;
        if (!baseDir.endsWith(File.separator)) {
            baseDir += File.separator;
        }
        String fullDir = baseDir + (subDir == null ? "" : subDir + File.separator);
        Path dirPath = Paths.get(fullDir);

        // 3. 创建目录（如果不存在）
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        // 4. 生成唯一文件名（保持原扩展名）
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFileName = UUID.randomUUID().toString() + "_" + System.currentTimeMillis() + extension;
        Path filePath = dirPath.resolve(newFileName);

        // 5. 保存文件
        Files.copy(file.getInputStream(), filePath);

        // 6. 构建可访问的 URL（注意：需保证 Nginx 或 Spring 静态资源映射正确）
        String accessUrl = accessImgPrefix;
        if (!accessUrl.endsWith("/")) {
            accessUrl += "/";
        }
        if (subDir != null) {
            accessUrl += subDir + "/";
        }
        accessUrl += newFileName;

        return accessUrl;
    }
}


