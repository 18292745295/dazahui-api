package com.tool.system.utils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.List;

/**
 * 免费抖音无水印解析（双API自动降级）
 * 支持：松鼠API（首选）、douyin.wtf（备用）
 * 完全免费、无需注册、无需token
 */
public class FreeDouyinParser {

    // 双API列表（自动切换）
    private static final List<String> API_LIST = Arrays.asList(
            "https://api.szfx.top/douyin/?url=",       // 松鼠API（免费、稳定）
            "https://api.douyin.wtf/api/download?url=" // douyin.wtf（开源备用）
    );

    private static final CloseableHttpClient HTTP_CLIENT = HttpClients.createDefault();

    /**
     * 解析抖音无水印视频链接
     * @param douyinUrl 抖音分享链接（如 https://v.douyin.com/nPjFSSNMmvQ/）
     * @return 无水印视频直链（失败返回 null）
     */
    public static String parse(String douyinUrl) {
        if (douyinUrl == null || douyinUrl.trim().isEmpty()) {
            System.err.println("抖音链接不能为空");
            return null;
        }

        // 遍历双API，任一成功即返回
        for (String api : API_LIST) {
            String result = callApi(api, douyinUrl);
            if (result != null) {
                return result;
            }
        }

        System.err.println("所有免费API均调用失败，请稍后重试");
        return null;
    }

    /**
     * 调用单个API
     */
    private static String callApi(String apiUrl, String douyinUrl) {
        try {
            String encodedUrl = URLEncoder.encode(douyinUrl, "UTF-8");
            HttpGet get = new HttpGet(apiUrl + encodedUrl);
            get.setHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");

            try (CloseableHttpResponse response = HTTP_CLIENT.execute(get)) {
                int code = response.getStatusLine().getStatusCode();
                String body = EntityUtils.toString(response.getEntity(), "UTF-8");

                // 成功
                if (code == 200) {
                    return extractVideoUrl(body, apiUrl);
                }

                // 402=额度用完、403=封禁、429=限流 → 直接切下一个API
                if (code == 402 || code == 403 || code == 429) {
                    System.out.println("API " + apiUrl + " 触发限流/封禁，自动切换下一个");
                    return null;
                }

                System.err.println("API " + apiUrl + " 失败，状态码：" + code);
                return null;
            }
        } catch (ClientProtocolException e) {
            System.err.println("API " + apiUrl + " 协议异常：" + e.getMessage());
        } catch (IOException e) {
            System.err.println("API " + apiUrl + " 网络异常：" + e.getMessage());
        }
        return null;
    }

    /**
     * 从响应体提取视频直链
     */
    private static String extractVideoUrl(String body, String apiUrl) {
        try {
            JSONObject json = JSON.parseObject(body);
            // 松鼠API：{"video":"xxx","type":"视频"}
            if (apiUrl.contains("szfx.top")) {
                return json.getString("video");
            }
            // douyin.wtf：{"download_url":"xxx"}
            if (apiUrl.contains("douyin.wtf")) {
                return json.getString("download_url");
            }
        } catch (Exception e) {
            System.err.println("JSON解析失败：" + e.getMessage());
        }
        return null;
    }

    // 测试入口
    public static void main(String[] args) {
        String testUrl = "https://v.douyin.com/nPjFSSNMmvQ/"; // 替换你的抖音链接
        String videoUrl = parse(testUrl);
        if (videoUrl != null) {
            System.out.println("✅ 无水印视频链接：\n" + videoUrl);
        } else {
            System.out.println("❌ 解析失败");
        }
    }
}