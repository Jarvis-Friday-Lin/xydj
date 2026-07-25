package com.chensq.admin.config;

import com.chensq.admin.config.properties.WxPayProperties;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MyConfiguration {
    @Bean
    public Config wxPayConfig(WxPayProperties properties){
        return new RSAAutoCertificateConfig.Builder()
            .merchantId(properties.getMchId())
            .privateKeyFromPath(properties.getPrivateKeyPath())
            .merchantSerialNumber(properties.getMerchantSerialNumber())
            .apiV3Key(properties.getApiV3key())
            .build();
    }
}
