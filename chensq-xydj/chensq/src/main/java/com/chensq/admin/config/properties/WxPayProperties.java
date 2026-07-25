package com.chensq.admin.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "wx")
public class WxPayProperties {
    private String appid;
    private String secret;

    private String mchId;
    private String merchantSerialNumber;
    private String privateKeyPath;
    private String apiV3key;
    private String notifyUrl;

    private int timeout;
}
