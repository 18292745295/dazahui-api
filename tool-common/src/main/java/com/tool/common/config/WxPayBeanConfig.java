package com.tool.common.config;

import com.tool.common.utils.WxPayConfig;
import com.wechat.pay.java.core.RSAPublicKeyConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import jakarta.annotation.Resource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(WxPayConfig.class)
public class WxPayBeanConfig {

    @Resource
    private WxPayConfig wxPayConfig;

    // 公钥模式核心配置Bean
    @Bean
    public RSAPublicKeyConfig wxPayPublicKeyConfig() throws Exception {
        return wxPayConfig.buildRsaPublicKeyConfig();
    }

    // 回调解析器，入参改为 RSAPublicKeyConfig
    @Bean
    public NotificationParser notificationParser(RSAPublicKeyConfig publicKeyConfig) {
        return new NotificationParser(publicKeyConfig);
    }
}