package com.tool.system.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.tool.system.domain.vo.VideoInfo;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 抖音解析工具类（TikHub 稳定版）
 */
public class DouyinParseUtilNo {

    // OkHttp 全局客户端
    private static final OkHttpClient HTTP_CLIENT;

    // ========== TikHub 配置（填你自己的） ==========
    private static final String TIKHUB_TOKEN = "hpQND50B2ga6wGqjItPK5ArtFSmCSYhHz0jYql+fUsaBpU25J3CYWhKVGQ=="; // 换成你的 token
    private static final String PARSE_API = "https://api.tikhub.io/api/v1/douyin/web/fetch_video_high_quality_play_url";
    // ==============================================

    // 正则：提取抖音19位数字视频ID
    private static final Pattern VIDEO_ID_PATTERN = Pattern.compile("\\d{19}");
    // 正则：提取原生短链接
    private static final Pattern SHORT_URL_PATTERN = Pattern.compile("https?://v\\.douyin\\.com/[^\\s]+", Pattern.CASE_INSENSITIVE);

    static {
        HTTP_CLIENT = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build();
    }

    /**
     * 对外统一入口
     */
    public static VideoInfo parse(String shareContent) throws IOException {
        if (shareContent == null || shareContent.trim().isEmpty()) {
            throw new RuntimeException("内容不能为空");
        }

        // 步骤1：优先提取原生短链接 v.douyin.com
        String pureShortUrl = extractShortUrl(shareContent);
        String targetUrl;

        if (pureShortUrl != null && !pureShortUrl.isEmpty()) {
            targetUrl = pureShortUrl;
        } else {
            // 步骤2：短链接不存在，提取19位视频ID，拼接标准网页链接
            String videoId = extractVideoId(shareContent);
            if (videoId == null || videoId.isEmpty()) {
                throw new RuntimeException("未识别到有效抖音视频ID");
            }
            targetUrl = "https://www.douyin.com/video/" + videoId;
        }

        System.out.println("转换后标准链接：" + targetUrl);

        // TikHub 接口参数：share_url + region=CN
        String encodeUrl = URLEncoder.encode(targetUrl, StandardCharsets.UTF_8.name());
        String requestUrl = PARSE_API + "?share_url=" + encodeUrl + "&region=CN";

        Request request = new Request.Builder()
                .url(requestUrl)
                .header("Authorization", "Bearer " + TIKHUB_TOKEN) // 关键：带 Token
                .header("User-Agent", "Mozilla/5.0 (iPhone; iOS 17.1; Scale/3.00)")
                .build();

        try (Response response = HTTP_CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("接口请求失败，状态码：" + response.code());
            }

            String body = response.body().string();
            System.out.println("TikHub 返回：" + body);
            JSONObject json = JSON.parseObject(body);

            if (json == null) {
                throw new RuntimeException("接口返回数据异常");
            }

            int code = json.getIntValue("code");
            if (code != 200) {
                String msg = json.getString("message_zh") == null ? "解析失败" : json.getString("message_zh");
                throw new RuntimeException(msg);
            }

            // TikHub 返回结构：data -> video_play_url / cover_url
            JSONObject data = json.getJSONObject("data");
            if (data == null) {
                throw new RuntimeException("未获取到视频数据");
            }

            String videoUrl = data.getString("video_play_url"); // 无水印直链
            String coverUrl = data.getString("cover_url");       // 封面

            // 封装返回实体
            VideoInfo info = new VideoInfo();
            info.setVideoUrl(videoUrl);
            info.setCoverUrl(coverUrl);
            return info;
        }
    }

    /**
     * 从文案中提取 v.douyin.com 原生短链接
     */
    private static String extractShortUrl(String content) {
        Matcher matcher = SHORT_URL_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().trim();
        }
        return null;
    }

    /**
     * 提取19位视频ID
     */
    private static String extractVideoId(String content) {
        Matcher matcher = VIDEO_ID_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group();
        }
        return null;
    }
}