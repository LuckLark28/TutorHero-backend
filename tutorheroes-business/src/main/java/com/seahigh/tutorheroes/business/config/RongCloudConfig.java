package com.seahigh.tutorheroes.business.config;

import io.rong.RongCloud;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author wangyonggang
 * @date 2023/6/14
 * @description
 */
@Configuration
@Data
public class RongCloudConfig {
    @Value("${im.app-key}")
    private String appKey;
    @Value("${im.app-secret}")
    private String appSecret;

    @Bean
    public RongCloud rongCloudInstance() {
        return RongCloud.getInstance(appKey, appSecret);
    }
}
