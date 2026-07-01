package com.tool.common.utils.tool;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

@Component
public class WanxAsyncRemoverUtils {

    private static String API_KEY;

    @Value("${wanxiang.key}")
    public void setApiKey(String key) {
        WanxAsyncRemoverUtils.API_KEY = key;
    }

    // 全局单例OkHttp，HTTP/1.1，超时拉满
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .pingInterval(10, TimeUnit.SECONDS)
            .protocols(Arrays.asList(Protocol.HTTP_1_1))
            .build();

    private static final String SUBMIT_TASK_URL = "https://dashscope.aliyuncs.com/api/v1/services/aigc/image2image/image-synthesis?async=true";

    /**
     * 核心：提交任务（含最佳prompt+动态尺寸）
     */
    public static String submitTask(String base64Image) throws IOException {
        // 1. 解析base64，获取原图尺寸
        BufferedImage originalImg = base64ToImage(base64Image);
        String size = calcOptimalSize(originalImg); // 动态尺寸

        // 2. 最强约束prompt（关键！防止乱改）
        JSONObject input = new JSONObject();
        input.put("function", "remove_watermark");
        input.put("base_image_url", base64Image);
        input.put("prompt", "Remove ONLY the watermark text. PRESERVE EVERYTHING ELSE 100% unchanged. Do NOT modify, enhance, color correct, sharpen, or regenerate any part of the image except the watermark. Keep all original details, colors, textures, objects exactly as they are.");
        input.put("negative_prompt", "change, modify, enhance, sharpen, color correction, distorted, deformed, blurry, ugly, extra objects, missing objects, utility pole, building, tree, face");

        // 3. 参数：关闭自动改写，动态尺寸
        JSONObject parameters = new JSONObject();
        parameters.put("n", 1);
        parameters.put("size", size);
        parameters.put("prompt_extend", false); // 禁止模型乱改prompt

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", "wanx2.1-imageedit");
        requestBody.put("input", input);
        requestBody.put("parameters", parameters);

        // 4. 发请求
        Request request = new Request.Builder()
                .url(SUBMIT_TASK_URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Content-Type", "application/json")
                .addHeader("X-DashScope-Async", "enable")
                .post(RequestBody.create(MediaType.parse("application/json"), requestBody.toJSONString()))
                .build();

        try (Response response = CLIENT.newCall(request).execute()) {
            String body = response.body().string();
            JSONObject json = JSONObject.parseObject(body);
            if (json.containsKey("output") && json.getJSONObject("output") != null) {
                return json.getJSONObject("output").getString("task_id");
            } else {
                System.err.println("提交失败：" + body);
                return null;
            }
        }
    }

    /**
     * 轮询结果（不变）
     */
    public static String pollTaskResult(String taskId) throws Exception {
        String queryUrl = "https://dashscope.aliyuncs.com/api/v1/tasks/" + taskId;
        int maxRetry = 60;
        int retryCount = 0;

        while (retryCount++ < maxRetry) {
            Request request = new Request.Builder()
                    .url(queryUrl)
                    .addHeader("Authorization", "Bearer " + API_KEY)
                    .get()
                    .build();

            try (Response response = CLIENT.newCall(request).execute()) {
                String body = response.body().string();
                JSONObject json = JSONObject.parseObject(body);
                JSONObject output = json.getJSONObject("output");
                String taskStatus = output.getString("task_status");

                if ("SUCCEEDED".equals(taskStatus)) {
                    JSONArray results = output.getJSONArray("results");
                    return results.getJSONObject(0).getString("url");
                } else if ("FAILED".equals(taskStatus)) {
                    System.err.println("任务失败：" + body);
                    return null;
                } else {
                    Thread.sleep(5000);
                }
            }
        }
        return null;
    }

    /**
     * 工具：计算最佳尺寸（保持比例，短边≤1024）
     */
    private static String calcOptimalSize(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        int shortSide = Math.min(w, h);
        if (shortSide <= 1024) {
            return w + "*" + h;
        }
        // 短边缩到1024，长边等比例
        double ratio = 1024.0 / shortSide;
        int newW = (int) (w * ratio);
        int newH = (int) (h * ratio);
        return newW + "*" + newH;
    }

    /**
     * 工具：base64转BufferedImage
     */
    private static BufferedImage base64ToImage(String base64) throws IOException {
        String data = base64.split(",")[1];
        byte[] bytes = Base64.getDecoder().decode(data);
        return ImageIO.read(new java.io.ByteArrayInputStream(bytes));
    }

    /**
     * 下载图片（不变）
     */
    public static void downloadImage(String imageUrl, String outputPath) throws IOException {
        URL url = new URL(imageUrl);
        BufferedImage img = ImageIO.read(url);
        ImageIO.write(img, "png", new File(outputPath));
    }
}