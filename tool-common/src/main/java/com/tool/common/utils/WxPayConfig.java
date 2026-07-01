package com.tool.common.utils;

import com.wechat.pay.java.core.RSAPublicKeyConfig;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import java.io.InputStream;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import jakarta.annotation.PostConstruct;

@Data
@ConfigurationProperties(prefix = "wxpay")
public class WxPayConfig {
    private String appId;
    private String mchId;
    private String mchSerialNo;
    private String v3Secret;
    private String privateKeyPath;
    private String notifyUrl;
    private String wxPublicKeyId;
    private String wxPublicKeyText;

    @jakarta.annotation.Resource
    private ResourceLoader resourceLoader;

    // 缓存商户私钥，全局只加载一次
    private PrivateKey merchantPrivateKey;

    public WxPayConfig(){}

    // 项目启动自动加载私钥、公钥
    @PostConstruct
    public void initKey() throws Exception {
        // 解析商户私钥
        Resource priResource = resourceLoader.getResource(privateKeyPath);
        String keyContent = new String(priResource.getInputStream().readAllBytes())
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s+", "");
        byte[] priDecode = Base64.getDecoder().decode(keyContent);
        PKCS8EncodedKeySpec priSpec = new PKCS8EncodedKeySpec(priDecode);
        this.merchantPrivateKey = KeyFactory.getInstance("RSA").generatePrivate(priSpec);
    }

    // 对外提供私钥getter
    public PrivateKey getMerchantPrivateKey() {
        return merchantPrivateKey;
    }

    /**
     * 构建公钥模式配置
     */
    public RSAPublicKeyConfig buildRsaPublicKeyConfig() throws Exception {
        // 直接使用缓存好的私钥，不再重复读取文件
        PrivateKey merchantPrivateKey = this.merchantPrivateKey;

        // 解析微信平台公钥
        String pubText = wxPublicKeyText
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s+", "")
                .replace("?", "");
        byte[] pubDecode = Base64.getDecoder().decode(pubText);
        X509EncodedKeySpec pubSpec = new X509EncodedKeySpec(pubDecode);
        PublicKey wxPublicKey = KeyFactory.getInstance("RSA").generatePublic(pubSpec);

        return new RSAPublicKeyConfig.Builder()
                .merchantId(mchId)
                .privateKey(merchantPrivateKey)
                .merchantSerialNumber(mchSerialNo)
                .apiV3Key(v3Secret)
                .publicKey(wxPublicKey)
                .publicKeyId(wxPublicKeyId)
                .build();
    }
}