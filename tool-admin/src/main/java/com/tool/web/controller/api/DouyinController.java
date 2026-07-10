package com.tool.web.controller.api;

import com.tool.common.annotation.Anonymous;
import com.tool.common.core.domain.AjaxResult;
import com.tool.common.core.domain.model.LoginUser;
import com.tool.common.utils.SecurityUtils;
import com.tool.system.domain.ToolUserOperation;
import com.tool.system.domain.vo.VideoInfo;
import com.tool.system.mapper.ToolUserOperationMapper;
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
import java.util.Date;
import java.util.Map;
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

    private static Logger log = LoggerFactory.getLogger(DouyinParseUtil.class);

    @Value("${vides-douyin.url}")
    private String PARSE_API;

    @Value("${vides-douyin.cookie:}")
    private String douyinCookie;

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
        try {
            //后端单独服务
            VideoInfo videoInfo = DouyinParseUtil.parse(url.trim(), PARSE_API + "/api/hybrid/video_data");
//            VideoInfo videoInfo = DouyinParseUtilOld.parse(url.trim());
//            String parse = FreeDouyinParser.parse(url.trim());
//            System.out.println("parse = " + parse);

            LoginUser loginUser = SecurityUtils.getLoginUser();
            ToolUserOperation toolUserOperation = new ToolUserOperation();
            toolUserOperation.setUserId(loginUser.getUserId());
            toolUserOperation.setInputName(url.trim());
            toolUserOperation.setOutputName(videoInfo.getVideoUrl());
            toolUserOperation.setCreateTime(new Date());
            toolUserOperation.setType("2");
            toolUserOperationMapper.insertToolUserOperation(toolUserOperation);

            return AjaxResult.success(videoInfo);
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

    /*@GetMapping("/proxy/video")
    public void proxyVideo(@RequestParam String url, HttpServletResponse response) throws IOException {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)  // 大视频可能需要更长时间
                .build();
        Request req = new Request.Builder().url(url).build();
        try (Response resp = client.newCall(req).execute()) {
            if (!resp.isSuccessful()) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                return;
            }
            // 保留原始 Content-Type（如 video/mp4）
            String contentType = resp.header("Content-Type");
            if (contentType != null) {
                response.setContentType(contentType);
            } else {
                response.setContentType("application/octet-stream");
            }
            // 若需要支持断点续传，可传递 Content-Length
            String contentLength = resp.header("Content-Length");
            if (contentLength != null) {
                response.setHeader("Content-Length", contentLength);
            }
            // 可选：设置下载文件名（仅作为提示，实际由视频组件决定）
            // response.setHeader("Content-Disposition", "attachment; filename=video.mp4");

            // 流式转发
            try (InputStream is = resp.body().byteStream();
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[8192];
                int len;
                while ((len = is.read(buffer)) != -1) {
                    os.write(buffer, 0, len);
                }
                os.flush();
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("代理下载失败");
        }
    }*/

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