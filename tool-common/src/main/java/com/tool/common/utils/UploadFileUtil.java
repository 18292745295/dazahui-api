package com.tool.common.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

@Component
public class UploadFileUtil {

    /**
     * 将 Base64 字符串保存为图片文件
     *
     * @param base64Data  Base64 字符串（可含 data:image/png;base64, 前缀，也可不含）
     * @param subDir      子目录（例如 "processed"、"origin" 等），可为 null 或空
     * @param fileName    自定义文件名（不含扩展名），若为 null 则自动生成 UUID
     * @return 图片的可访问 URL
     * @throws IOException 文件写入失败时抛出
     */
    public static String uploadBase64ToFile(String base64Data, String subDir, String fileName, String uploadImgDir, String accessImgPrefix) throws IOException {
        // 1. 校验入参
        if (!StringUtils.hasText(base64Data)) {
            throw new IllegalArgumentException("Base64 数据不能为空");
        }

        // 2. 去除可能的 data:image/xxx;base64, 前缀
        String cleanBase64 = base64Data;
        if (base64Data.contains(",")) {
            // 取逗号后的部分
            cleanBase64 = base64Data.substring(base64Data.indexOf(",") + 1);
        }
        // 去除所有空白字符（包括换行、空格）
        cleanBase64 = cleanBase64.replaceAll("\\s+", "");

        // 3. Base64 解码为字节数组
        byte[] fileBytes;
        try {
            fileBytes = Base64.getDecoder().decode(cleanBase64);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Base64 字符串格式无效", e);
        }

        // 4. 确定文件扩展名（默认 png）
        String extension = ".png";
        // 如果有 data:image/ 前缀，尝试提取类型
        if (base64Data.startsWith("data:image/")) {
            String mimeType = base64Data.substring(0, base64Data.indexOf(";"));
            String type = mimeType.substring(mimeType.indexOf("/") + 1);
            if ("jpeg".equalsIgnoreCase(type) || "jpg".equalsIgnoreCase(type)) {
                extension = ".jpg";
            } else if ("png".equalsIgnoreCase(type)) {
                extension = ".png";
            } else if ("gif".equalsIgnoreCase(type)) {
                extension = ".gif";
            } else if ("webp".equalsIgnoreCase(type)) {
                extension = ".webp";
            }
        }

        // 5. 生成文件名
        String finalFileName;
        if (StringUtils.hasText(fileName)) {
            // 如果自定义文件名不包含扩展名，则补上
            if (!fileName.contains(".")) {
                finalFileName = fileName + extension;
            } else {
                finalFileName = fileName;
            }
        } else {
            // 自动生成：UUID + 时间戳
            finalFileName = UUID.randomUUID().toString() + "_" + System.currentTimeMillis() + extension;
        }

        // 6. 构建存储目录
        String baseDir = uploadImgDir;
        if (!baseDir.endsWith(File.separator)) {
            baseDir += File.separator;
        }
        String fullDir = baseDir + (subDir == null ? "" : subDir + File.separator);
        Path dirPath = Paths.get(fullDir);

        // 7. 创建目录（如果不存在）
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        // 8. 写入文件
        Path filePath = dirPath.resolve(finalFileName);
        try (FileOutputStream fos = new FileOutputStream(filePath.toFile())) {
            fos.write(fileBytes);
            fos.flush();
        } catch (IOException e) {
            throw new IOException("写入文件失败: " + filePath.toString(), e);
        }

        // 9. 构建可访问的 URL
        String url = accessImgPrefix;
        if (!url.endsWith("/")) {
            url += "/";
        }
        if (subDir != null && !subDir.isEmpty()) {
            url += subDir + "/";
        }
        url += finalFileName;

        return url;
    }
}