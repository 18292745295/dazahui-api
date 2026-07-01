//package com.tool.web.controller.api;
//
//import cn.hutool.core.map.MapUtil;
//import cn.hutool.http.HttpRequest;
//import cn.hutool.http.HttpUtil;
//import cn.hutool.core.io.FileUtil;
//import cn.hutool.core.util.ReUtil;
//import org.jsoup.Jsoup;
//import org.jsoup.nodes.Document;
//import org.jsoup.nodes.Element;
//import com.alibaba.fastjson.JSONObject;
//import java.io.File;
//import java.util.HashMap;
//
///*
// * @Discription: 抖音视频解析测试
// * @Author: bx.zhao
// * @Date: 2026/6/22 10:11
// */
//public class DouyinParser {
//
//    // 1. 定义一个模拟手机浏览器的 User-Agent，这点至关重要
//    private static final String MOBILE_UA = "Mozilla/5.0 (Linux; Android 11; SM-G9910) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.114 Mobile Safari/537.36";
//
//    public static void main(String[] args) {
//        // 2. 从抖音复制的带水印分享文本
//        String shareText = "0.53 复制打开抖音，看看【恨心.的作品】莫怪大雨磅礴 人生本就风雨兼程.  https://v.douyin.com/Bx3e_i1cejU/ :7pm 05/12 bAg:/ L@w.Sl ";
//        parseAndDownload(shareText);
//    }
//
//    public static void parseAndDownload(String shareText) {
//        // --- 步骤 1: 从分享文本中提取纯净的分享短链接 ---
//        String shortUrl = ReUtil.getGroup0("https?://v\\.douyin\\.com/[a-zA-Z0-9_/]+", shareText);
//        if (shortUrl == null) {
//            System.out.println("未找到有效的抖音分享链接！");
//            return;
//        }
//        System.out.println("步骤1: 提取到短链接: " + shortUrl);
//
//        // --- 步骤 2: 模拟请求，获取短链接重定向后的真实网页地址 ---
//        // 发起一个GET请求，并设置请求头，然后从响应头中取出 'Location' 字段
//        String realUrl = HttpRequest.get(shortUrl)
//                .header("User-Agent", MOBILE_UA)
//                .execute()
//                .header("Location");
//        if (realUrl == null) {
//            System.out.println("获取重定向地址失败！");
//            return;
//        }
//        System.out.println("步骤2: 获取到真实网页地址: " + realUrl);
//
//        // --- 步骤 3: 获取真实网页的HTML源码，并从中提取视频信息的JSON数据 ---
//        String html = HttpUtil.get(realUrl);
//        Document doc = Jsoup.parse(html);
//
//        // 寻找包含视频数据的 <script> 标签。抖音数据通常在 id="RENDER_DATA" 或某个特定script中
//        // 这个方法需要根据实际情况调整，以下是一种常见模式
//        Element scriptElement = doc.select("script#RENDER_DATA").first();
//        if (scriptElement == null) {
//            // 如果没找到，尝试另一种方式：搜索包含 'window._SSR_HYDRATED_DATA' 的script
//            scriptElement = doc.select("script:containsData(window._SSR_HYDRATED_DATA)").first();
//            if (scriptElement == null) {
//                System.out.println("未找到包含视频数据的script标签！");
//                return;
//            }
//            String scriptData = scriptElement.data();
//            // 提取JSON部分，这里需要根据实际情况进行字符串处理
//            // 例如，可能包含 "window._SSR_HYDRATED_DATA = " 前缀
//            String jsonStr = scriptData.substring(scriptData.indexOf("{"));
//            JSONObject json = JSONObject.parseObject(jsonStr);
//
//            // 根据实际JSON路径提取无水印URL，这里是一个常见路径示例
//            String noWatermarkUrl = json.getJSONObject("videoInfoRes")
//                                      .getJSONObject("item_list")
//                                      .getJSONArray("video")
//                                      .getJSONObject(0)
//                                      .getString("play_addr_lowbr");
//            if (noWatermarkUrl == null) {
//                System.out.println("未能从JSON中解析到无水印地址！");
//                return;
//            }
//            System.out.println("步骤3: 获取到无水印视频地址: " + noWatermarkUrl);
//            // --- 步骤 4: 下载视频文件到本地 ---
//            String fileName = "douyin_video_" + System.currentTimeMillis() + ".mp4";
//            File videoFile = new File(fileName);
//            long size = HttpUtil.downloadFile(noWatermarkUrl, videoFile);
//            System.out.println("步骤4: 下载完成！保存为 " + fileName + "，文件大小: " + size + " bytes");
//        }
//    }
//}