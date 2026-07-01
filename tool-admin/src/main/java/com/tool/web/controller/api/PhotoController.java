package com.tool.web.controller.api;

import com.alibaba.fastjson.JSONObject;
import com.tool.common.core.domain.AjaxResult;
import com.tool.common.core.domain.entity.SysUser;
import com.tool.common.core.domain.model.LoginUser;
import com.tool.common.utils.DateUtils;
import com.tool.common.utils.SecurityUtils;
import com.tool.common.utils.tool.ImageUtils;
import com.tool.common.utils.tool.WanxAsyncRemoverUtils;
import com.tool.system.domain.ToolUserOperation;
import com.tool.system.mapper.SysUserMapper;
import com.tool.system.mapper.ToolUserOperationMapper;
import com.tool.system.utils.VipUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Base64;
import java.util.UUID;


import java.util.*;
import java.util.concurrent.TimeUnit;


/*
 * @Discription: 处理图片水印-阿里云收费
 * @Author: bx.zhao
 * @Date: 2026/5/31 20:50
 */
@Tag(name = "图片处理")
@RestController
@RequestMapping("/api/photo")
public class PhotoController {

    private Logger logger = LoggerFactory.getLogger(PhotoController.class);

    @Autowired
    private ToolUserOperationMapper toolUserOperationMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    /*
     * @Discription: 去水印
     * @Author: bx.zhao
     * @Date: 2026/5/31 21:04
     * @param file
     * @param userId
     * @Return java.lang.String
     */
    @Transactional(rollbackFor = Exception.class)
    @Operation(summary = "去水印")
    @PostMapping("/removeWatermark")
    public AjaxResult removeWatermark(@RequestParam("file") MultipartFile file) throws Exception
    {
        LoginUser loginUser = SecurityUtils.getLoginUser();

        SysUser sysUser = sysUserMapper.selectUserById(loginUser.getUserId());
        if (sysUser == null) {
            return AjaxResult.error("用户不存在");
        }

        logger.info("用户：{}，在{}，开始使用高阶版图片去水印", sysUser.getOpenId(), DateUtils.getTime());

        //判断会员是否过期
        boolean vipValid = VipUtil.isVipValid(sysUser);
        if (!vipValid) {
            Long vipLevel = sysUser.getVipLevel() == null ? 0L : sysUser.getVipLevel();
            Integer advancedNum = sysUser.getAdvancedNum() == null ? 0 : sysUser.getAdvancedNum();
            if (vipLevel <= 0 && advancedNum <= 0) {
                return AjaxResult.error("您的高阶版次数已使用完");
            }

            if (advancedNum > 0) {
                sysUser.setAdvancedNum(advancedNum - 1);
            }

            sysUser.setVipLevel(0L);
            sysUser.setVipStart("");
            sysUser.setVipEnd("");
            sysUserMapper.updateUserVipByUserId(sysUser.getUserId(), sysUser.getAdvancedNum(), sysUser.getVipStart(), sysUser.getVipEnd());
        }

        // 1. 读取并编码图片为Base64
        byte[] imageBytes = ImageUtils.multipartFileToByteArray(file);
        String base64Image = Base64.getEncoder().encodeToString(imageBytes);
        String imageDataUrl = "data:image/jpeg;base64," + base64Image;

        // 2. 提交异步任务，获取 taskId
        String taskId = WanxAsyncRemoverUtils.submitTask(imageDataUrl);
        if (taskId == null) {
            System.err.println("任务提交失败，请检查网络或API Key。");
            return AjaxResult.error("任务提交失败，请检查网络或API Key。");
        }
        System.out.println("任务已提交，Task ID: " + taskId);

        // 3. 轮询任务结果，获取最终图片URL
        String resultImageUrl = WanxAsyncRemoverUtils.pollTaskResult(taskId);
        if (resultImageUrl == null) {
            System.err.println("任务处理失败或超时。");
            return AjaxResult.error("任务处理失败或超时。");
        }
//        System.out.println("图片处理成功，开始下载...");

        // 4. 下载图片并保存到本地
//        BufferedImage outputImage = ImageIO.read(new URL(resultImageUrl));
//        ImageIO.write(outputImage, "png", new File(""));
//        System.out.println("去水印成功！结果已保存至: " + "OUTPUT_IMAGE_PATH");

//        String resultImageUrl = "https://other-6181.oss-cn-shanghai.aliyuncs.com/watermark/fa9624b678b54615a5c0ca2aba98954b.jpg";

//        String result = ImageUtils.urlToBase64(resultImageUrl);

        ToolUserOperation toolUserOperation = new ToolUserOperation();
        toolUserOperation.setUserId(loginUser.getUserId());
        toolUserOperation.setInputName(file.getOriginalFilename());
        toolUserOperation.setOutputName(resultImageUrl);
        toolUserOperation.setCreateTime(new Date());
        toolUserOperation.setType("1");
        toolUserOperationMapper.insertToolUserOperation(toolUserOperation);
        return AjaxResult.success("处理成功", resultImageUrl);
    }

    // 服务器临时文件目录（Linux /tmp ，Windows 自行修改为 D:/temp/photo/）
    private static final String TEMP_DIR = "/tmp/photo_temp/";
    // 图片最大长边限制，超过则压缩
    private static final int MAX_LONG_SIDE = 2000;
    // AI 任务最大重试次数
    private static final int MAX_AI_RETRY = 2;

    static {
        File dir = new File(TEMP_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    @PostMapping("/removeWatermarkNew")
    public JSONObject removeWatermarkNew(@RequestParam("file") MultipartFile file) {
        JSONObject result = new JSONObject();
        File tempFile = null;
        try {
            // 1. 生成唯一临时文件名
            String fileName = UUID.randomUUID() + ".jpg";
            tempFile = new File(TEMP_DIR + fileName);
            file.transferTo(tempFile);

            // 2. 读取图片，超大图自动压缩
            BufferedImage srcImage = ImageIO.read(tempFile);
            BufferedImage targetImage = compressImage(srcImage, MAX_LONG_SIDE);

            // 3. 图片转为 Base64
            String base64Image = imageToBase64(targetImage);

            // 4. AI 任务 失败重试逻辑
            String finalImageUrl = null;
            int retry = 0;
            while (retry <= MAX_AI_RETRY) {
                String taskId = WanxAsyncRemoverUtils.submitTask(base64Image);
                if (taskId == null) {
                    retry++;
                    Thread.sleep(1000);
                    continue;
                }
                finalImageUrl = WanxAsyncRemoverUtils.pollTaskResult(taskId);
                if (finalImageUrl != null) {
                    break;
                }
                retry++;
                Thread.sleep(1000);
            }

            if (finalImageUrl == null) {
                result.put("code", 500);
                result.put("msg", "图片处理失败，请稍后重试");
                return result;
            }

            // 成功返回
            result.put("code", 200);
            result.put("data", finalImageUrl);

        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "服务器异常");
        } finally {
            // 强制清理临时文件
            if (tempFile != null && tempFile.exists()) {
                boolean delete = tempFile.delete();
                System.out.println("临时文件清理：" + (delete ? "成功" : "失败"));
            }
        }
        return result;
    }

    /**
     * 图片等比例压缩，限制最大长边
     */
    private BufferedImage compressImage(BufferedImage srcImg, int maxLongSide) {
        int width = srcImg.getWidth();
        int height = srcImg.getHeight();

        // 无需压缩
        if (width <= maxLongSide && height <= maxLongSide) {
            return srcImg;
        }

        // 计算缩放比例
        double scale;
        if (width >= height) {
            scale = (double) maxLongSide / width;
        } else {
            scale = (double) maxLongSide / height;
        }

        int newWidth = (int) (width * scale);
        int newHeight = (int) (height * scale);

        BufferedImage newImg = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = newImg.createGraphics();
        // 高质量缩放，减少失真
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(srcImg, 0, 0, newWidth, newHeight, null);
        g2d.dispose();
        return newImg;
    }

    /**
     * BufferedImage 转 Base64（拼接 data:image 前缀）
     */
    private String imageToBase64(BufferedImage image) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", bos);
        byte[] bytes = bos.toByteArray();
        bos.close();
        return "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(bytes);
    }

    /*
     * @Discription: 高阶版图片去水印下载图片
     * @Author: bx.zhao
     * @Date: 2026/6/27 14:19
     * @param url
     * @param response
     */
    @GetMapping("/proxy/download")
    public void proxyDownload(@RequestParam String url, HttpServletResponse response) throws IOException {
        logger.info("代理下载请求：{}", url);
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .build();
        Request req = new Request.Builder().url(url).build();
        try (Response resp = client.newCall(req).execute()) {
            if (!resp.isSuccessful()) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("下载源不可用");
                return;
            }
            // 正确获取 Content-Type（从 OkHttp Response）
            // 在后端代理方法中，获取到 resp 后
            String contentType = resp.header("Content-Type");

            // 如果 OSS 返回的 Content-Type 不是图片类型，则根据 URL 后缀强制指定
            if (contentType == null || !contentType.startsWith("image/")) {
                if (url.matches(".*\\.(png|jpg|jpeg|gif|webp)")) {
                    // 根据后缀设置正确的 Content-Type，例如 image/png
                    contentType = "image/png";
                    response.setContentType(contentType);
                }
            }
            // 透传 Content-Length
            String contentLength = resp.header("Content-Length");
            if (contentLength != null) {
                response.setHeader("Content-Length", contentLength);   // ✅ 使用 setHeader
            }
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
    }

}


