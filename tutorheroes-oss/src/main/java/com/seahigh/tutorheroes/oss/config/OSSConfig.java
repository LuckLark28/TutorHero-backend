package com.seahigh.tutorheroes.oss.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * @author wangyonggang
 * @date 2023/4/11
 * @description
 */
@RefreshScope
@Configuration
@Data
public class OSSConfig {
    @Value("${oss.endpoint}")
    private String endpoint;
    @Value("${oss.bucket}")
    private String bucket;
    @Value("${oss.access-key-id}")
    private String accessKeyId;
    @Value("${oss.access-key-secret}")
    private String accessKeySecret;
    @Value("${oss.type}")
    private Integer ossType;

    /**
     * 最大上传长度单位m，默认2G
     */
    @Value("${oss.max-length:2048}")
    private Integer maxLength;
}
