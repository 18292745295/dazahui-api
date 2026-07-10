package com.tool.system.service.impl;

import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@Service
public class IOPaintService {

    @Value("${iopaint.url}")
    private String iopaintUrl;

    @Value("${iopaint.max-image-size:1024}")
    private int maxImageSize;

    private final OkHttpClient client;
    private final Semaphore semaphore = new Semaphore(5); // 同时只处理1个请求，防崩溃

    public IOPaintService() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .build();
    }

    /**
     * 处理图片去水印
     * @param imageFile 原图
     * @param maskFile  遮罩图（黑白）
     * @return 修复后的图片字节数组
     */
    public byte[] inpaint(MultipartFile imageFile, MultipartFile maskFile) throws IOException, InterruptedException {
        // 限流：最多同时处理1个请求，等待5秒超时
        if (!semaphore.tryAcquire(60, TimeUnit.SECONDS)) {
            throw new RuntimeException("服务器繁忙，请稍后再试");
        }
        try {
            // 1. 读取并缩放图片（防止大图导致OOM）
            BufferedImage originalImage = ImageIO.read(imageFile.getInputStream());
            BufferedImage maskImage = ImageIO.read(maskFile.getInputStream());

            // 确保遮罩与原图尺寸一致（若不一致，强制缩放mask）
            if (maskImage.getWidth() != originalImage.getWidth() ||
                    maskImage.getHeight() != originalImage.getHeight()) {
                // 缩放mask到原图尺寸
                BufferedImage scaledMask = new BufferedImage(
                        originalImage.getWidth(), originalImage.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
                Graphics2D g = scaledMask.createGraphics();
                g.drawImage(maskImage, 0, 0, originalImage.getWidth(), originalImage.getHeight(), null);
                g.dispose();
                maskImage = scaledMask;
            }

            // 缩放图片到最大边长限制
            BufferedImage resizedOriginal = resizeImage(originalImage, maxImageSize);
            BufferedImage resizedMask = resizeImage(maskImage, maxImageSize);

            // 转换为Base64（注意：IOPaint要求PNG格式）
            String imageBase64 = encodeToBase64(resizedOriginal, "png");
            String maskBase64 = encodeToBase64(resizedMask, "png");

            // 2. 构建JSON请求：新增 "mask_blur":5 遮罩模糊参数
            String json = String.format("{\"image\":\"%s\",\"mask\":\"%s\",\"mask_blur\":2}", imageBase64, maskBase64);
            RequestBody body = RequestBody.create(
                    MediaType.parse("application/json; charset=utf-8"),
                    json
            );
            Request request = new Request.Builder()
                    .url(iopaintUrl)
                    .post(body)
                    .build();

            // 3. 执行请求并返回结果
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new IOException("IOPaint调用失败，HTTP: " + response.code());
                }
                if (response.body() == null) {
                    throw new IOException("响应为空");
                }
                return response.body().bytes();
            }
        } finally {
            semaphore.release();
        }
    }

    /**
     * 缩放图片，保持宽高比，长边不超过 maxSize
     */
    private BufferedImage resizeImage(BufferedImage src, int maxSize) {
        int w = src.getWidth();
        int h = src.getHeight();
        if (w <= maxSize && h <= maxSize) {
            return src;
        }
        double scale = Math.min((double) maxSize / w, (double) maxSize / h);
        int newW = (int) (w * scale);
        int newH = (int) (h * scale);
        BufferedImage resized = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resized.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(src, 0, 0, newW, newH, null);
        g.dispose();
        return resized;
    }

    /**
     * 将BufferedImage编码为Base64字符串
     */
    private String encodeToBase64(BufferedImage image, String format) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, format, baos);
        return Base64.getEncoder().encodeToString(baos.toByteArray());
    }
}