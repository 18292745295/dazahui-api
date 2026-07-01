package com.tool.web.controller.api;

import com.tool.common.annotation.Anonymous;
import com.tool.common.core.domain.AjaxResult;
import com.tool.system.domain.ToolPayOrder;
import com.tool.system.domain.vo.PayOrderVo;
import com.tool.system.mapper.ToolPayOrderMapper;
import com.tool.system.service.PayService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/*
 * @Discription: 虚拟订单支付
 * @Author: bx.zhao
 * @Date: 2026/6/29 15:06
 */
@Anonymous
@RestController
@RequestMapping("/api/pay")
public class PayController {

    private static final Logger logger = LoggerFactory.getLogger(PayController.class);
    private static final String TOKEN = "dazahui618";

    @Value("${wechat.appKey}")
    private String appKey;

    @Resource
    private PayService payService;

    /*
     * @Discription: 创建订单
     * @Author: bx.zhao
     * @Date: 2026/6/29 15:05
     * @param payOrderVo
     * @Return com.tool.common.core.domain.AjaxResult
     */
    @PostMapping("/createOrder")
    public AjaxResult createOrder(@RequestBody PayOrderVo payOrderVo) throws Exception  {
        return AjaxResult.success(payService.createOrder(payOrderVo));
    }

    /**
     * GET 验证
     */
    @GetMapping("/callback")
    public String verifyUrl(@RequestParam("signature") String signature,
                            @RequestParam("timestamp") String timestamp,
                            @RequestParam("nonce") String nonce,
                            @RequestParam("echostr") String echostr) {
        try {
            String[] arr = {TOKEN, timestamp, nonce};
            Arrays.sort(arr);
            String content = arr[0] + arr[1] + arr[2];
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(content.getBytes());
            String computed = byteToHex(digest);
            if (computed.equals(signature)) {
                return echostr;
            } else {
                logger.warn("验证签名失败");
                return "fail";
            }
        } catch (Exception e) {
            logger.error("验证异常", e);
            return "fail";
        }
    }

    /**
     * POST 发货回调
     */
    /*@PostMapping("/callback")
    public String handlePayCallback(@RequestBody String requestBody) {
        try {
            logger.info("收到回调: {}", requestBody);
            JSONObject root = JSON.parseObject(requestBody);
            String event = root.getString("Event");
            if (!"minigame_h5_goods_deliver_notify".equals(event)) {
                return "{\"ErrCode\":0,\"ErrMsg\":\"Success\"}";
            }

            JSONObject miniGame = root.getJSONObject("MiniGame");
            String payEventSig = miniGame.getString("PayEventSig");
            String payloadStr = miniGame.getString("Payload");

            // 验签
            if (!PaySignUtil.verifyPayEventSig(payloadStr, payEventSig, appKey)) {
                logger.error("PayEventSig 验签失败");
                return "{\"ErrCode\":-1,\"ErrMsg\":\"Invalid signature\"}";
            }

            JSONObject payload = JSON.parseObject(payloadStr);
            String openId = payload.getString("OpenId");
            String outTradeNo = payload.getString("OutTradeNo");
            String transactionId = payload.getJSONObject("WeChatPayInfo").getString("TransactionId");

            // 发货
            String result = payService.payNotify(outTradeNo, transactionId, openId);
            if ("SUCCESS".equals(result)) {
                return "{\"ErrCode\":0,\"ErrMsg\":\"Success\"}";
            } else {
                return "{\"ErrCode\":-1,\"ErrMsg\":\"发货失败\"}";
            }
        } catch (Exception e) {
            logger.error("回调处理异常", e);
            return "{\"ErrCode\":-1,\"ErrMsg\":\"" + e.getMessage() + "\"}";
        }
    }*/

    private String byteToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(b & 0xFF);
            if (hex.length() == 1) sb.append('0');
            sb.append(hex);
        }
        return sb.toString();
    }

    /**
     * 米大师虚拟支付发货回调 xpay_goods_deliver_notify
     */
//    @PostMapping("/callback")
    public String callback(@RequestBody String body) {
        return payService.callback(body);
    }


    /**
     * 米大师虚拟支付异步回调地址
     * 米大师后台配置该接口完整公网POST地址
     */
    @PostMapping("/callback")
    public String midasNotify(HttpServletRequest request) throws Exception {
        // 1. 获取米大师回调原始请求体
        String notifyBody = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
        logger.info("微信明文推送支付报文：{}", notifyBody);
        return payService.midasNotify(notifyBody);
    }

    @Autowired
    private ToolPayOrderMapper toolPayOrderMapper;

    @GetMapping("/getOrderStatus")
    public AjaxResult getOrderStatus(String orderNo) {
        ToolPayOrder order = toolPayOrderMapper.selectToolPayOrderByOrderNo(orderNo);
        if (order == null) {
            return AjaxResult.error("订单不存在");
        }
        // 仅返回订单支付状态，不暴露敏感数据
        Map<String,Object> map = new HashMap<>();
        map.put("payStatus", order.getPayStatus());
        return AjaxResult.success(map);
    }

}