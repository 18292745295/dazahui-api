//package com.tool.web.controller.api;
//
//import org.apache.http.client.methods.CloseableHttpResponse;
//import org.apache.http.client.methods.HttpGet;
//import org.apache.http.impl.client.CloseableHttpClient;
//import org.apache.http.impl.client.HttpClients;
//import org.springframework.http.HttpHeaders;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//import jakarta.servlet.http.HttpServletResponse;
//import java.io.BufferedInputStream;
//import java.io.IOException;
//import java.io.InputStream;
//import java.io.OutputStream;
//
///*
// * @Discription: 视频下载
// * @Author: bx.zhao
// * @Date: 2026/6/22 10:34
// */
//@RestController
//public class VideoProxyController {
//
//    private static final CloseableHttpClient HTTP_CLIENT = HttpClients.createDefault();
//    private static final String USER_AGENT = "Mozilla/5.0 (iPhone; iOS 17.0; Scale/3.00) Mobile/15E148";
//    private static final String REFERER = "https://www.douyin.com/";
//
//    @GetMapping("/api/video/proxy")
//    public void proxyVideo(@RequestParam("videoUrl") String videoUrl, HttpServletResponse response) {
//        HttpGet httpGet = new HttpGet(videoUrl);
//        httpGet.setHeader("User-Agent", USER_AGENT);
//        httpGet.setHeader("Referer", REFERER);
//
//        // 硬编码视频类型，彻底规避MediaType常量不存在问题
//        response.setContentType("video/mp4");
//        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=video.mp4");
//        response.setHeader("Cache-Control", "no-cache");
//
//        try (CloseableHttpResponse resp = HTTP_CLIENT.execute(httpGet);
//             InputStream in = new BufferedInputStream(resp.getEntity().getContent());
//             OutputStream out = response.getOutputStream()) {
//
//            byte[] buffer = new byte[8 * 1024];
//            int len;
//            while ((len = in.read(buffer)) != -1) {
//                out.write(buffer, 0, len);
//            }
//            out.flush();
//        } catch (IOException e) {
//            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
//        }
//    }
//}