package com.tool.common.utils;

import org.apache.commons.codec.binary.Hex;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

public class PaySignUtil {

    /**
     * 生成虚拟支付 pay_sig（MD5 方式，不依赖 DigestUtils）
     */
    public static String generatePaySig(Map<String, Object> params, String appKey) {
        List<String> keys = new ArrayList<>(params.keySet());
        Collections.sort(keys);
        StringBuilder sb = new StringBuilder();
        for (String key : keys) {
            if (!"pay_sig".equals(key)) {
                sb.append(key).append('=').append(params.get(key)).append('&');
            }
        }
        sb.append("key=").append(appKey);

        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(sb.toString().getBytes(StandardCharsets.UTF_8));
            // 使用 Hex 工具转为大写十六进制字符串
            return Hex.encodeHexString(digest).toUpperCase();
        } catch (Exception e) {
            throw new RuntimeException("MD5加密失败", e);
        }
    }

    /**
     * 验证 PayEventSig（HMAC-SHA256）
     */
    public static boolean verifyPayEventSig(String payload, String payEventSig, String appKey) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(appKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKey);
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String calculated = Hex.encodeHexString(hash);
            return calculated.equals(payEventSig);
        } catch (Exception e) {
            return false;
        }
    }
}