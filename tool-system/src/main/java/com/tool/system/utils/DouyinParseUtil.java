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
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 抖音解析工具类（适配自建服务 Douyin_TikTok_Download_API）
 * 支持视频、图文、实况照片的类型识别与视频提取
 */
public class DouyinParseUtil {

    private static Logger logger = LoggerFactory.getLogger(DouyinParseUtil.class);

    private static final OkHttpClient HTTP_CLIENT = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();

    // 正则：提取抖音短链接或视频ID链接
    private static final Pattern SHORT_URL_PATTERN = Pattern.compile(
            "https?://v\\.douyin\\.com/[^\\s]+|https?://www\\.douyin\\.com/video/\\d+",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * 对外统一入口：解析分享内容，返回视频信息
     * @param shareContent 用户输入的文本（可能包含链接和描述）
     * @return VideoInfo 包含视频地址和封面地址
     * @throws IOException 网络异常
     * @throws RuntimeException 解析失败或内容类型不支持
     */
    public static VideoInfo parse(String shareContent, String PARSE_API_URL) throws IOException {
        if (shareContent == null || shareContent.trim().isEmpty()) {
            throw new RuntimeException("分享内容不能为空");
        }

        // 1. 提取纯净链接
        String pureUrl = extractPureUrl(shareContent);
        if (pureUrl == null) {
            throw new RuntimeException("未识别到有效的抖音链接");
        }
        System.out.println("提取到的纯净链接：" + pureUrl);

        // 2. 调用自建解析服务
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

            // 3. 判断内容类型
            int awemeType = data.getIntValue("aweme_type"); // 0=视频, 2=图文, 68=实况照片
            System.out.println("内容类型 aweme_type = " + awemeType);

            // 4. 针对不同类型处理
            String videoUrl = null;
            String coverUrl = null;

            if (awemeType == 0) {
                // 纯视频：正常提取
                videoUrl = extractVideoUrlFromData(data);
                coverUrl = extractCoverUrlFromData(data);
                if (videoUrl == null) {
                    throw new RuntimeException("视频地址提取失败");
                }
            } else if (awemeType == 2 || awemeType == 61) {
                // 图文/笔记：不支持视频下载
                throw new RuntimeException("该内容为图文笔记，暂不支持视频下载");
            } else if (awemeType == 68) {
                // 实况照片：不支持视频下载
                throw new RuntimeException("该内容为实况照片，暂不支持视频下载");
            } else {
                throw new RuntimeException("未知内容类型，暂不支持");
            }

            // 5. 封装返回
            VideoInfo videoInfo = new VideoInfo();
            videoInfo.setVideoUrl(videoUrl);
            videoInfo.setCoverUrl(coverUrl);

            if (videoInfo.getVideoUrl() != null && videoInfo.getVideoUrl().startsWith("http://")) {
                videoUrl = videoUrl.replace("http://", "https://");
            }
            videoInfo.setVideoUrl(videoUrl);
            return videoInfo;
        }
    }

    /**
     * 从 data 中提取视频播放地址（优先取 1080p，否则取 play_addr）
     */
    private static String extractVideoUrlFromData(JSONObject data) {
        JSONObject videoObj = data.getJSONObject("video");
        if (videoObj == null) {
            return null;
        }

        // 优先取 1080p 清晰度
        JSONObject playAddr = videoObj.getJSONObject("play_addr_1080p");
        if (playAddr == null) {
            playAddr = videoObj.getJSONObject("play_addr");
        }
        if (playAddr == null) {
            return null;
        }

        JSONArray urlList = playAddr.getJSONArray("url_list");
        if (urlList != null && !urlList.isEmpty()) {
            return urlList.getString(0); // 取第一个地址
        }
        return null;
    }

    /**
     * 从 data 中提取封面地址
     */
    private static String extractCoverUrlFromData(JSONObject data) {
        // 尝试从 video.cover 取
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
        // 如果 video 里没有，尝试从 data.cover 取
        JSONObject cover = data.getJSONObject("cover");
        if (cover != null) {
            JSONArray urlList = cover.getJSONArray("url_list");
            if (urlList != null && !urlList.isEmpty()) {
                return urlList.getString(0);
            }
        }
        return null;
    }

    /**
     * 从原始文本中提取第一条抖音链接
     */
    private static String extractPureUrl(String content) {
        if (content == null) return null;
        Matcher matcher = SHORT_URL_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().trim();
        }
        return null;
    }
}