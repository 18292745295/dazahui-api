//package com.tool.web.controller.api;
//
//import com.tool.common.annotation.Anonymous;
//import jakarta.annotation.Resource;
//import org.springframework.core.io.FileSystemResource;
//import org.springframework.http.HttpEntity;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.util.LinkedMultiValueMap;
//import org.springframework.util.MultiValueMap;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.client.RestTemplate;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.File;
//import java.util.Map;
//import java.util.UUID;
//
//@Anonymous
//@RestController
//@RequestMapping("/ai")
//public class AiController {
//
//    @Resource
//    private RestTemplate restTemplate;
//
//    // Python LaMa服务地址
//    private static final String LAMA_URL = "http://62.234.102.211:8000/inpaint";
//    // 本地临时文件存储目录
//    private static final String TMP_DIR = "/www/wwwroot/tmp_img/";
//    // 静态图片访问前缀（宝塔静态站点，可直接访问图片）
//    private static final String STATIC_URL_PREFIX = "http://62.234.102.211/static/";
//
//    /**
//     * 小程序去水印接口
//     * @param originImg 原图文件
//     * @param maskImg 涂抹蒙版文件
//     */
//    @PostMapping("/removeLamaPython")
//    public String removeWatermark(
//            @RequestParam("originImg") MultipartFile originImg,
//            @RequestParam("maskImg") MultipartFile maskImg
//    ) {
//        // 1. 参数校验
//        if (originImg.isEmpty() || maskImg.isEmpty()) {
////            return Result.fail(400, "原图或蒙版文件不能为空");
//        }
//        // 限制单文件最大2M
//        if (originImg.getSize() > 2 * 1024 * 1024 || maskImg.getSize() > 2 * 1024 * 1024) {
////            return Result.fail(400, "图片不能超过2MB");
//        }
//
//        try {
//            // 2. 创建临时文件夹
//            File tmpDir = new File(TMP_DIR);
//            if (!tmpDir.exists()) tmpDir.mkdirs();
//            String uid = UUID.randomUUID().toString();
//            // 保存临时文件
//            File originFile = new File(TMP_DIR + uid + "_origin.png");
//            File maskFile = new File(TMP_DIR + uid + "_mask.png");
//            originImg.transferTo(originFile);
//            maskImg.transferTo(maskFile);
//
//            // 3. 组装表单文件，转发给Python
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
//            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
//            body.add("origin", new FileSystemResource(originFile));
//            body.add("mask", new FileSystemResource(maskFile));
//            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);
//
//            // 4. 调用LaMa AI服务
//            Map<String, Object> resp = restTemplate.postForObject(LAMA_URL, request, Map.class);
//            if (!"200".equals(String.valueOf(resp.get("code")))) {
////                return Result.fail(500, "AI修复失败：" + resp.get("msg"));
//            }
//
//            // 5. 读取Python返回的修复图片，移动到静态目录供小程序访问
//            String resultLocalPath = (String) resp.get("result_file");
//            File resultFile = new File(resultLocalPath);
//            File staticOutDir = new File("/www/wwwroot/static/");
//            if (!staticOutDir.exists()) staticOutDir.mkdirs();
//            File targetFile = new File(staticOutDir, uid + "_result.png");
//            resultFile.renameTo(targetFile);
//
//            // 6. 删除临时文件，释放磁盘
//            originFile.delete();
//            maskFile.delete();
//            resultFile.delete();
//
//            // 7. 返回可公网访问的图片URL给小程序
//            String accessUrl = STATIC_URL_PREFIX + uid + "_result.png";
////            return Result.success(accessUrl);
//
//        } catch (Exception e) {
//            e.printStackTrace();
////            return Result.fail(500, "服务异常：" + e.getMessage());
//        }
//        return "";
//    }
//}