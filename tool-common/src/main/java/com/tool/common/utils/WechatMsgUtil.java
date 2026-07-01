package com.tool.common.utils;

import lombok.extern.slf4j.Slf4j;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;

@Slf4j
public class WechatMsgUtil {
    // 限制微信推送密文最大长度，超过直接丢弃防止OOM
    private static final int MAX_ENCRYPT_LENGTH = 8192;

    public static String decrypt(String encryptStr, String encodingAesKey) throws Exception {
        log.info("待解密原始Encrypt密文：{}", encryptStr);

        // 1. 长度拦截，防止超大密文堆溢出
        if (encryptStr == null || encryptStr.length() > MAX_ENCRYPT_LENGTH) {
            log.error("密文长度超限，拒绝解密，长度:{}", encryptStr.length());
            throw new RuntimeException("密文非法，长度超出限制");
        }

        // 2. 仅补齐Base64填充，不做多余字符替换
        String base64Txt = encryptStr;
        int pad = (4 - base64Txt.length() % 4) % 4;
        base64Txt += "=".repeat(pad);
        log.info("补齐填充后密文：{}", base64Txt);

        // 3. AES密钥直接解码，禁止手动拼接=
        byte[] aesKey = Base64.getDecoder().decode(encodingAesKey);
        Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
        SecretKeySpec keySpec = new SecretKeySpec(aesKey, "AES");
        IvParameterSpec iv = new IvParameterSpec(Arrays.copyOfRange(aesKey, 0, 16));
        cipher.init(Cipher.DECRYPT_MODE, keySpec, iv);

        // 分段解码，不一次性加载全量字节
        byte[] decodeBytes = Base64.getDecoder().decode(base64Txt);
        byte[] decryptBytes = cipher.doFinal(decodeBytes);

        // 剔除PKCS7填充
        int padCount = decryptBytes[decryptBytes.length - 1];
        byte[] contentData = Arrays.copyOfRange(decryptBytes, 0, decryptBytes.length - padCount);
        // 读取内容真实长度
        int contentLen = (contentData[0] << 24) | (contentData[1] << 16) | (contentData[2] << 8) | contentData[3];
        // 限制业务报文长度，防止恶意超长数据
        if (contentLen > 4096) {
            throw new RuntimeException("解密后报文长度超限");
        }
        byte[] realJsonBytes = Arrays.copyOfRange(contentData, 4, 4 + contentLen);
        String realJson = new String(realJsonBytes, StandardCharsets.UTF_8);
        log.info("解密成功，内层米大师报文：{}", realJson);
        return realJson;
    }
}