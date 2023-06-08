package com.seahigh.tutorheroes.business.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @author wangyonggang
 * @date 2023/6/8
 * @description
 */
@Data
@Configuration
public class EmailServerConfig {

    @Value("${email.accessKeyId}")
    private String accessKeyId;

    @Value("${email.accessKeySecret}")
    private String accessKeySecret;

    @Value("${email.accountName}")
    private String accountName;

    private Integer addressType = 1;

    private String fromAlias = "TutorHeroes";

    private Boolean replyToAddress = false;

}
