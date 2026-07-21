package com.tool.web.controller.api;

import com.tool.common.annotation.Anonymous;
import com.tool.common.core.domain.AjaxResult;
import com.tool.common.core.domain.model.LoginUser;
import com.tool.common.utils.SecurityUtils;
import com.tool.system.domain.ToolUserOperation;
import com.tool.system.domain.vo.VideoInfo;
import com.tool.system.mapper.ToolUserOperationMapper;
import com.tool.system.utils.DouYiDouApiClientUtils;
import com.tool.system.utils.DouyinParseUtil;
import jakarta.servlet.http.HttpServletResponse;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

import org.springframework.web.util.UriComponentsBuilder;

/*
 * @Discription: 抖音视频解析
 * @Author: bx.zhao
 * @Date: 2026/6/22 10:10
 */
@RestController
@RequestMapping("/api/douyin")
public class DouyinController {

    private static final SimpleDateFormat yyyyMMdd = new SimpleDateFormat("yyyy-MM-dd");

    private static Logger log = LoggerFactory.getLogger(DouyinParseUtil.class);

    @Value("${vides-douyin.url}")
    private String PARSE_API;

    @Value("${vides-douyin.cookie:}")
    private String douyinCookie;

    @Value("${douyidou.appid}")
    private String appId;

    @Value("${douyidou.appSecret}")
    private String appSecret;

    @Value("${douyidou.baseUrl}")
    private String baseUrl;

    @Autowired
    private ToolUserOperationMapper toolUserOperationMapper;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();

    /*
     * @Discription: 解析抖音视频地址
     * @Author: bx.zhao
     * @Date: 2026/6/22 14:50
     * @param param
     * @Return com.tool.common.core.domain.AjaxResult
     */
    @PostMapping("/parse")
    public AjaxResult parse(@RequestBody Map<String, String> param) {
        String url = param.get("url");
        if (url == null || url.trim().isEmpty()) {
            return AjaxResult.error("链接不能为空");
        }

        LoginUser loginUser = SecurityUtils.getLoginUser();

        try {

            int todayUseNum = 30;
            Map<String, Object> hashMap = new HashMap<>();
            hashMap.put("userId", loginUser.getUserId());
            hashMap.put("createTime", yyyyMMdd.format(new Date()));
            int countUseNum = toolUserOperationMapper.countUseNumByUserId(hashMap);

            if (countUseNum > todayUseNum) {
                throw new RuntimeException("今日视频解析次数已达上限" + todayUseNum + "次，请明天再来！");
            }

            DouYiDouApiClientUtils douYiDouApiClient = new DouYiDouApiClientUtils(appId, appSecret, baseUrl);
            Map<String, Object> response = douYiDouApiClient.make(url);
            if (response == null || !response.get("code").equals(0)) {
                throw new RuntimeException("解析失败，地址有误");
            }

            ToolUserOperation toolUserOperation = new ToolUserOperation();
            toolUserOperation.setUserId(loginUser.getUserId());
            toolUserOperation.setInputName(url);
            toolUserOperation.setOutputName("");
            toolUserOperation.setCreateTime(new Date());
            toolUserOperation.setType("2");
            toolUserOperationMapper.insertToolUserOperation(toolUserOperation);

            return AjaxResult.success(response.get("data"));
            /*if (url.contains("douyin")) {
                //后端单独服务
                VideoInfo videoInfo = DouyinParseUtil.parse(url.trim(), PARSE_API + "/api/hybrid/video_data");

                LoginUser loginUser = SecurityUtils.getLoginUser();
                ToolUserOperation toolUserOperation = new ToolUserOperation();
                toolUserOperation.setUserId(loginUser.getUserId());
                toolUserOperation.setInputName(url.trim());
                toolUserOperation.setOutputName(videoInfo.getVideoUrl());
                toolUserOperation.setCreateTime(new Date());
                toolUserOperation.setType("2");
                toolUserOperationMapper.insertToolUserOperation(toolUserOperation);

                return AjaxResult.success(videoInfo);
            } else {
                DouYiDouApiClientUtils douYiDouApiClient = new DouYiDouApiClientUtils(appId, appSecret, baseUrl);
                Map<String, Object> response = douYiDouApiClient.make(url);
                if (response == null || !response.get("code").equals(0)) {
                    throw new RuntimeException("解析失败，地址有误");
                }

                return AjaxResult.success(response);
            }*/

            /*Map<String, Object> hashMap = new HashMap<>();
            List<String> video = new ArrayList<>();
            video.add("https://aweme.snssdk.com/aweme/v1/play/?video_id=v0300fg10000d98gb37og65p9lmi5g40&line=0&file_id=14bc481284804f319bfe04d59b67ba93&is_play_url=1&source=PackSourceEnum_AWEME_DETAIL&aid=6920");
            video.add("https://aweme.snssdk.com/aweme/v1/play/?video_id=v0300fg10000d98gb3fog65l5dght1q0&line=0&file_id=30e5e9a1e6e24d23a7795981e844f199&is_play_url=1&source=PackSourceEnum_AWEME_DETAIL&aid=6920");
            video.clear();

            List<String> images = new ArrayList<>();
            images.add("https://p3-pc-sign.douyinpic.com/tos-cn-i-0813c001/ocBRADBuIC3K0Ei2dfeBA0xAdLhuIg77A6AAi1~tplv-dy-aweme-images:q75.webp?lk3s=138a59ce&x-expires=1787018400&x-signature=BFCFJIXlhKbTtCdESstaB9Bsq3s%3D&from=327834062&s=PackSourceEnum_AWEME_DETAIL&se=false&sc=image&biz_tag=aweme_images&l=20260719105846D7304FCFA1A7EAC33E52");
            images.add("https://p3-pc-sign.douyinpic.com/tos-cn-i-0813c001/os1BER7AABi23gAAvBpCfidxLADcuI76eIK0PA~tplv-dy-aweme-images:q75.webp?lk3s=138a59ce&x-expires=1787018400&x-signature=Etd8vz3T6HlFEg3x1%2FmIGZz79f8%3D&from=327834062&s=PackSourceEnum_AWEME_DETAIL&se=false&sc=image&biz_tag=aweme_images&l=20260719105846D7304FCFA1A7EAC33E52");

            List<String> audio = new ArrayList<>();
            audio.add("https://sf11-cdn-tos.douyinstatic.com/obj/tos-cn-ve-2774/o4bDrgnT8KO541jeLzM2FC7aK6AQoggbAGefnD");

            hashMap.put("video", video);
            hashMap.put("images", images);
            hashMap.put("cover", "https://p3-pc-sign.douyinpic.com/tos-cn-p-0015/o8EQFwhBRIWHaXhipPBBvyAviaByAl1YIQE17~noop.jpeg?lk3s=138a59ce&x-expires=1785636000&x-signature=G%2BJLATqIuDukuGSKiSxujl%2B9w3E%3D&from=327834062&s=PackSourceEnum_AWEME_DETAIL&se=false&biz_tag=pcweb_cover&l=20260719105846D7304FCFA1A7EAC33E52");
            hashMap.put("type", "");
            hashMap.put("title", "");
            hashMap.put("text", "#生活碎片");
            hashMap.put("audio", audio);
            hashMap.put("platform", 1);
            hashMap.put("id", "7660910985867918562");

            HashMap<String, String> author = new HashMap<>();
            author.put("avatar", "https://p3-pc.douyinpic.com/aweme/720x720/aweme-avatar/tos-cn-avt-0015_acb76be2921f55d3d625face90350618.jpeg?from=327834062");
            author.put("nickname", "0218");
            author.put("id", "MS4wLjABAAAAldLRInuTCrsvuQMmQWgRagPjCiuolRS144pDEV_K9OOVadFsKKgvDd4Nug2z8W7z");
            hashMap.put("author", author);
            hashMap.put("message", "ok");

            return AjaxResult.success(hashMap);*/

        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error("解析失败" + e.getMessage());
        }
    }

    @GetMapping("/proxy/video")
    public void proxyVideo(@RequestParam("url") String url, HttpServletResponse response) throws IOException {
        // 使用 OkHttp 或 HttpClient 发送请求，携带必要的 header
        Request request = new Request.Builder()
                .url(url)
                .header("Referer", "https://www.douyin.com/")      // 核心！
                .header("User-Agent", "Mozilla/5.0 (iPhone; CPU iPhone OS 14_0 like Mac OS X)")
                .header("Accept", "video/mp4")
                .build();

        try (Response videoResponse = httpClient.newCall(request).execute()) {
            response.setStatus(videoResponse.code());
            if (videoResponse.isSuccessful()) {
                // 复制响应头（Content-Type、Content-Length 等）
                videoResponse.headers().names().forEach(name -> {
                    response.setHeader(name, videoResponse.header(name));
                });
                // 写入视频流
                response.getOutputStream().write(videoResponse.body().bytes());
            }
        }
    }

    @GetMapping("/download")
    public String downloadVideo(String videoUrl) throws Exception {
        String encodedUrl = URLEncoder.encode(videoUrl, StandardCharsets.UTF_8);
        String apiUrl = PARSE_API + "/api/download?url=" + encodedUrl;

        HttpURLConnection conn = (HttpURLConnection) new URL(apiUrl).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        int code = conn.getResponseCode();
        if (code != 200) {
            throw new RuntimeException("请求失败，状态码: " + code);
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        }
    }
}