package com.tool.web.controller.api;

import com.tool.common.core.domain.InpaintDTO;
import com.tool.common.core.domain.model.LoginUser;
import com.tool.common.utils.Base64MultipartFile;
import com.tool.common.utils.DateUtils;
import com.tool.common.utils.SecurityUtils;
import com.tool.common.utils.UploadFileUtil;
import com.tool.system.domain.ToolUserOperation;
import com.tool.system.mapper.ToolUserOperationMapper;
import com.tool.system.service.impl.IOPaintService;
import com.tool.system.utils.DouyinParseUtil;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.logging.SimpleFormatter;

/*
 * @Discription: ai去图片水印
 * @Author: bx.zhao
 * @Date: 2026/6/22 10:13
 */
@RestController
@RequestMapping("/ai")
public class InpaintController {

    private Logger logger = LoggerFactory.getLogger(DouyinParseUtil.class);

    // 从配置文件读取存储根目录
    // 从 application.yml 读取配置的上传根目录
    @Value("${file.upload.imgDir:}")
    private String uploadImgDir;

    // 从配置读取访问 URL 前缀（如 http://your-domain.com/images/）
    @Value("${file.access.imgPrefix:}")
    private String accessImgPrefix;

    @Autowired
    private IOPaintService iopaintService;

    @Autowired
    private ToolUserOperationMapper toolUserOperationMapper;

    @PostMapping("/removeImg")
    public ResponseEntity<Map<String, Object>> removeWatermark(@RequestBody InpaintDTO dto) {
        logger.info("{}开始处理擦除图片中涂抹的区域...", DateUtils.getTime());
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Map<String, Object> resultMap = new HashMap<>();
        try {
            // 1. 解码base64
            byte[] imageBytes = Base64.getDecoder().decode(dto.getImage());
            byte[] maskBytes = Base64.getDecoder().decode(dto.getMask());

            MultipartFile imageFile = new Base64MultipartFile(imageBytes, "source.png");
            MultipartFile maskFile = new Base64MultipartFile(maskBytes, "mask.png");

            // 打印字节长度，方便排查两张图尺寸是否一致
            System.out.println("原图字节长度：" + imageBytes.length);
            System.out.println("遮罩字节长度：" + maskBytes.length);

            // 2. 异步调用IOPaint，20秒超时防止卡死转圈
            CompletableFuture<byte[]> future = CompletableFuture.supplyAsync(() -> {
                try {
                    return iopaintService.inpaint(imageFile, maskFile);
                } catch (IOException | InterruptedException e) {
                    throw new RuntimeException("IOPaint处理异常", e);
                }
            });

            byte[] outputBytes;
            try {
                // 最多等待20秒
                outputBytes = future.get(20, TimeUnit.SECONDS);
            } catch (TimeoutException e) {
                resultMap.put("code", 500);
                resultMap.put("msg", "AI修复超时，请缩小图片重试");
                return ResponseEntity.ok(resultMap);
            }

            // 3. 结果二进制转base64返回前端
            String resultBase64 = Base64.getEncoder().encodeToString(outputBytes);
            String url = UploadFileUtil.uploadBase64ToFile(resultBase64, "", "", uploadImgDir, accessImgPrefix);

            logger.info("{}图片中涂抹的区域已擦除完成，图片地址：{}", DateUtils.getTime(), url);
            resultMap.put("code", 200);
            resultMap.put("data", url);
            resultMap.put("msg", "success");

            ToolUserOperation toolUserOperation = new ToolUserOperation();
            toolUserOperation.setUserId(loginUser.getUserId());
            toolUserOperation.setInputName("");
            toolUserOperation.setOutputName("");
            toolUserOperation.setCreateTime(new Date());
            toolUserOperation.setType("1");
//            toolUserOperation.setOutputName(url);
            toolUserOperationMapper.insertToolUserOperation(toolUserOperation);

        } catch (IllegalArgumentException e) {
            resultMap.put("code", 500);
            resultMap.put("msg", "base64解码失败，图片数据损坏");
        } catch (Exception e) {
            e.printStackTrace();
            resultMap.put("code", 500);
            resultMap.put("msg", "服务处理异常：" + e.getMessage());
        }
        return ResponseEntity.ok(resultMap);
    }
}