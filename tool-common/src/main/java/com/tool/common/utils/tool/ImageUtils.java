package com.tool.common.utils.tool;

import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;

public class ImageUtils {

    /**
     * 将图片文件转换为 Base64 字符串
     * @param imagePath 图片文件路径
     * @return Base64 编码的字符串
     * @throws IOException 文件读写异常
     */
    public static String encodeImageToBase64(String imagePath) throws IOException {
        // 1. 读取图片文件的所有字节
        byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
        // 2. 使用 Java 标准库进行 Base64 编码
        String base64String = Base64.getEncoder().encodeToString(imageBytes);
        // 3. 添加 data URL 前缀
        String imageType = getImageType(imagePath);
        return "data:image/" + imageType + ";base64," + base64String;
    }

    /**
     * 根据文件扩展名获取 MIME 类型
     */
    private static String getImageType(String imagePath) {
        if (imagePath.toLowerCase().endsWith(".png")) {
            return "png";
        } else if (imagePath.toLowerCase().endsWith(".gif")) {
            return "gif";
        } else {
            // 默认返回 jpeg
            return "jpeg";
        }
    }

    /**
     * MultipartFile 转 byte[]
     */
    public static byte[] multipartFileToByteArray(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return new byte[0];
        }
        // 核心：通过输入流读取字节数组
        try (InputStream inputStream = file.getInputStream()) {
            return inputStream.readAllBytes();
        }
    }

    /**
     * 将网络图片地址（http/https）转为 Base64 编码
     * @param imageUrl 图片地址：https://xxx.jpg
     * @return base64 字符串（带前缀 data:image/png;base64,xxx）
     */
    public static String urlToBase64(String imageUrl) throws Exception {
        URL url = new URL(imageUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        try (InputStream inputStream = conn.getInputStream();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, len);
            }

            // 转 Base64
            byte[] imageBytes = outputStream.toByteArray();
            String base64 = Base64.getEncoder().encodeToString(imageBytes);

            // 拼接可直接显示的前缀
            return "data:image/png;base64," + base64;
        } finally {
            conn.disconnect();
        }
    }
}