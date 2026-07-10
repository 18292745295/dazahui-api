package com.tool.system.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.tool.system.domain.vo.VideoInfo;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DouyinParseUtil {

    private static Logger logger = LoggerFactory.getLogger(DouyinParseUtil.class);

    private static final OkHttpClient HTTP_CLIENT = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();

    private static final Pattern SHORT_URL_PATTERN = Pattern.compile(
            "https?://v\\.douyin\\.com/[^\\s]+|https?://www\\.douyin\\.com/video/\\d+",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * 对外统一入口：解析分享内容，返回视频/图片信息
     * 对于 aweme_type=2（图文）和 aweme_type=68（实况）统一提取所有图片的静态帧
     */
    public static VideoInfo parse(String shareContent, String PARSE_API_URL) throws IOException {
        if (shareContent == null || shareContent.trim().isEmpty()) {
            throw new RuntimeException("分享内容不能为空");
        }

        String pureUrl = extractPureUrl(shareContent);
        if (pureUrl == null) {
            throw new RuntimeException("未识别到有效的抖音链接");
        }
        System.out.println("提取到的纯净链接：" + pureUrl);

        String encodedUrl = URLEncoder.encode(pureUrl, StandardCharsets.UTF_8.name());
        String requestUrl = PARSE_API_URL + "?url=" + encodedUrl;

        Request request = new Request.Builder()
                .url(requestUrl)
                .header("User-Agent", "Mozilla/5.0 (iPhone; CPU iPhone OS 14_0 like Mac OS X)")
                .get()
                .build();

        try (Response response = HTTP_CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("解析服务请求失败，状态码：" + response.code());
            }

            String body = response.body().string();
            System.out.println("解析服务返回：" + body);

            JSONObject json = JSON.parseObject(body);
            if (json == null) {
                throw new RuntimeException("解析服务返回数据异常");
            }

            int code = json.getIntValue("code");
            if (code != 200) {
                String msg = json.getString("msg");
                throw new RuntimeException("解析失败：" + (msg != null ? msg : "未知错误"));
            }

            JSONObject data = json.getJSONObject("data");
            if (data == null) {
                throw new RuntimeException("未获取到视频数据");
            }

            int awemeType = data.getIntValue("aweme_type");
            System.out.println("内容类型 aweme_type = " + awemeType);

            VideoInfo videoInfo = new VideoInfo();
            String videoUrl = null;
            String coverUrl = null;
            List<String> imageUrls = null;

            if (awemeType == 0) {
                // 普通视频
                videoUrl = extractVideoUrlFromData(data);
                coverUrl = extractCoverUrlFromData(data);
                if (videoUrl == null) {
                    throw new RuntimeException("视频地址提取失败");
                }
            } else if (awemeType == 2 || awemeType == 68) {
                // 静态图文（2）或实况（68）：统一提取所有图片的静态帧
                JSONArray images = data.getJSONArray("images");
                if (images == null || images.isEmpty()) {
                    throw new RuntimeException("未找到图片数据");
                }
                imageUrls = new ArrayList<>();
                for (int i = 0; i < images.size(); i++) {
                    JSONObject img = images.getJSONObject(i);
                    // 优先使用 url_list，若为空则尝试 download_url_list
                    JSONArray urlList = img.getJSONArray("url_list");
                    if (urlList == null || urlList.isEmpty()) {
                        urlList = img.getJSONArray("download_url_list");
                    }
                    if (urlList != null && !urlList.isEmpty()) {
                        imageUrls.add(urlList.getString(0));
                    } else {
                        // 如果两者都为空，记录警告并跳过
                        System.out.println("警告：第 " + (i+1) + " 张图片没有可用的 URL");
                    }
                }
                if (imageUrls.isEmpty()) {
                    throw new RuntimeException("未提取到任何图片地址");
                }
                coverUrl = imageUrls.get(0);
                videoInfo.setImageUrlList(imageUrls);
                videoUrl = null; // 明确不设置视频地址
            } else {
                // 其他类型（如 61, 4 等）尝试作为普通视频处理
                videoUrl = extractVideoUrlFromData(data);
                coverUrl = extractCoverUrlFromData(data);
                if (videoUrl == null) {
                    throw new RuntimeException("无法识别的内容类型，且未提取到视频");
                }
            }

            videoInfo.setVideoUrl(videoUrl);
            videoInfo.setCoverUrl(coverUrl);

            // 强制 HTTPS
            if (videoInfo.getVideoUrl() != null && videoInfo.getVideoUrl().startsWith("http://")) {
                videoInfo.setVideoUrl(videoInfo.getVideoUrl().replace("http://", "https://"));
            }
            return videoInfo;
        }
    }

    /*public static VideoInfo parse(String shareContent, String PARSE_API_URL) throws IOException {
        if (shareContent == null || shareContent.trim().isEmpty()) {
            throw new RuntimeException("分享内容不能为空");
        }

        String pureUrl = extractPureUrl(shareContent);
        if (pureUrl == null) {
            throw new RuntimeException("未识别到有效的抖音链接");
        }
        System.out.println("提取到的纯净链接：" + pureUrl);

        String encodedUrl = URLEncoder.encode(pureUrl, StandardCharsets.UTF_8.name());
        String requestUrl = PARSE_API_URL + "?url=" + encodedUrl;

        Request request = new Request.Builder()
                .url(requestUrl)
                .header("User-Agent", "Mozilla/5.0 (iPhone; CPU iPhone OS 14_0 like Mac OS X)")
                .get()
                .build();

        try (Response response = HTTP_CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("解析服务请求失败，状态码：" + response.code());
            }

            String body = response.body().string();
            System.out.println("解析服务返回：" + body);

            JSONObject json = JSON.parseObject(body);
            if (json == null) {
                throw new RuntimeException("解析服务返回数据异常");
            }

            int code = json.getIntValue("code");
            if (code != 200) {
                String msg = json.getString("msg");
                throw new RuntimeException("解析失败：" + (msg != null ? msg : "未知错误"));
            }

            JSONObject data = json.getJSONObject("data");
            if (data == null) {
                throw new RuntimeException("未获取到视频数据");
            }

            int awemeType = data.getIntValue("aweme_type");
            System.out.println("内容类型 aweme_type = " + awemeType);

            VideoInfo videoInfo = new VideoInfo();
            String videoUrl = null;
            String coverUrl = null;
            List<String> imageUrls = null;

            if (awemeType == 0) {
                // 普通视频
                videoUrl = extractVideoUrlFromData(data);
                coverUrl = extractCoverUrlFromData(data);
                if (videoUrl == null) throw new RuntimeException("视频地址提取失败");
            } else if (awemeType == 2 || awemeType == 68) {
                // 静态图文 或 实况图：统一提取所有图片的静态帧
                JSONArray images = data.getJSONArray("images");
                if (images == null || images.isEmpty()) throw new RuntimeException("未找到图片数据");
                imageUrls = new ArrayList<>();
                for (int i = 0; i < images.size(); i++) {
                    JSONObject img = images.getJSONObject(i);
                    JSONArray urlList = img.getJSONArray("url_list");
                    if (urlList == null || urlList.isEmpty()) {
                        urlList = img.getJSONArray("download_url_list");
                    }
                    if (urlList != null && !urlList.isEmpty()) {
                        imageUrls.add(urlList.getString(0));
                    }
                }
                if (imageUrls.isEmpty()) throw new RuntimeException("未提取到图片地址");
                coverUrl = imageUrls.get(0);
                videoInfo.setImageUrlList(imageUrls);
                videoUrl = null; // 无视频地址，前端进入图片分支
            } else {
                // 其他类型（如 61, 4, 等）尝试作为普通视频处理
                videoUrl = extractVideoUrlFromData(data);
                coverUrl = extractCoverUrlFromData(data);
                if (videoUrl == null) throw new RuntimeException("无法识别的内容类型，且未提取到视频");
            }

            videoInfo.setVideoUrl(videoUrl);
            videoInfo.setCoverUrl(coverUrl);

            if (videoInfo.getVideoUrl() != null && videoInfo.getVideoUrl().startsWith("http://")) {
                videoInfo.setVideoUrl(videoInfo.getVideoUrl().replace("http://", "https://"));
            }
            return videoInfo;
        }
    }*/

    private static String extractVideoUrlFromData(JSONObject data) {
        JSONObject videoObj = data.getJSONObject("video");
        if (videoObj == null) return null;

        String[] keys = {"play_addr_1080p", "play_addr_720p", "play_addr"};
        for (String key : keys) {
            JSONObject addr = videoObj.getJSONObject(key);
            if (addr != null) {
                JSONArray urlList = addr.getJSONArray("url_list");
                if (urlList != null && !urlList.isEmpty()) {
                    return urlList.getString(0);
                }
            }
        }

        JSONObject download = videoObj.getJSONObject("download_addr");
        if (download != null) {
            JSONArray urlList = download.getJSONArray("url_list");
            if (urlList != null && !urlList.isEmpty()) {
                return urlList.getString(0);
            }
        }
        return null;
    }

    private static String extractCoverUrlFromData(JSONObject data) {
        JSONObject videoObj = data.getJSONObject("video");
        if (videoObj != null) {
            JSONObject cover = videoObj.getJSONObject("cover");
            if (cover != null) {
                JSONArray urlList = cover.getJSONArray("url_list");
                if (urlList != null && !urlList.isEmpty()) {
                    return urlList.getString(0);
                }
            }
        }
        JSONObject cover = data.getJSONObject("cover");
        if (cover != null) {
            JSONArray urlList = cover.getJSONArray("url_list");
            if (urlList != null && !urlList.isEmpty()) {
                return urlList.getString(0);
            }
        }
        return null;
    }

    private static String extractPureUrl(String content) {
        if (content == null) return null;
        Matcher matcher = SHORT_URL_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().trim();
        }
        return null;
    }
}