package com.chensq.common.config;

import lombok.Data;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 读取项目相关配置
 *
 * @author Lion Li
 */

@Data
@Component
@ConfigurationProperties(prefix = "chensq")
public class ChenSqConfig {

    /**
     * 项目名称
     */
    private static String name;

    /**
     * 版本
     */
    private String version;

    /**
     * 版权年份
     */
    private String copyrightYear;

    /**
     * 实例演示开关
     */
    private boolean demoEnabled;

    /**
     * 缓存懒加载
     */
    private boolean cacheLazy;

    /**
     * 获取地址开关
     */
    @Getter
    private static boolean addressEnabled;

    private static String profile;

    public void setAddressEnabled(boolean addressEnabled) {
        ChenSqConfig.addressEnabled = addressEnabled;
    }

    @Value("${chensq.profile}")
    public void setProfile(String profile) {
        ChenSqConfig.profile = profile;
    }

    @Value("${chensq.name}")
    public void setName(String name) {
        ChenSqConfig.name = name;
    }

    public static String getProfile() {
        return profile;
    }

    public static String getName() {
        return name;
    }
}
