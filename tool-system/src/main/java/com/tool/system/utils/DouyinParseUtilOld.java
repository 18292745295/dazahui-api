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

/*
 * @Discription: 抖音解析工具类（适配新版第三方接口返回结构）
 *              目前每天调用会限流-返回429
 * @Author: bx.zhao
 * @Date: 2026/6/22 14:49
 */
public class DouyinParseUtilOld {

    // OkHttp 全局客户端
    private static final OkHttpClient HTTP_CLIENT;
    // 第三方解析接口地址
    private static final String PARSE_API = "https://apione.apibyte.cn/douyinparse?url=";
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

        // 步骤3：URL编码后请求第三方接口
        String encodeUrl = URLEncoder.encode(targetUrl, StandardCharsets.UTF_8.name());
        String requestUrl = PARSE_API + encodeUrl;

        Request request = new Request.Builder()
                .url(requestUrl)
                .header("User-Agent", "Mozilla/5.0 (iPhone; iOS 17.1; Scale/3.00)")
                .build();

        try (Response response = HTTP_CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("接口请求失败，状态码：" + response.code());
            }

            String body = response.body().string();
            System.out.println("第三方接口返回：" + body);
            JSONObject json = JSON.parseObject(body);

            if (json == null) {
                throw new RuntimeException("接口返回数据异常");
            }

            int code = json.getIntValue("code");
            if (code != 200) {
                String msg = json.getString("msg") == null ? "解析失败" : json.getString("msg");
                throw new RuntimeException(msg);
            }

            // 适配新结构：数据都在 data 里
            JSONObject data = json.getJSONObject("data");
            if (data == null) {
                throw new RuntimeException("未获取到视频数据");
            }

            String type = data.getString("type");
            if ("note".equals(type)) {
                throw new RuntimeException("该内容为图文/实况照片，暂不支持视频下载");
            }

            // 封面地址
            String coverUrl = data.getString("cover");
            // 视频地址，优先取1080p，没有则取play_url
            String videoUrl = null;
            JSONObject videoObj = data.getJSONObject("video");
            if (videoObj != null) {
                videoUrl = videoObj.getString("1080p");
                if (videoUrl == null || videoUrl.isEmpty()) {
                    videoUrl = videoObj.getString("play_url");
                }
            }

            // 如果仍为空，尝试从 data 根级取值
            if (videoUrl == null || videoUrl.isEmpty()) {
                videoUrl = data.getString("play_url");
            }
            if (videoUrl == null || videoUrl.isEmpty()) {
                videoUrl = data.getString("video_url");
            }
            if (videoUrl == null || videoUrl.isEmpty()) {
                videoUrl = data.getString("url");
            }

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