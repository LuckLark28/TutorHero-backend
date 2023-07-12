package com.seahigh.tutorheroes.business.config;

import com.aliyun.auth.credentials.Credential;
import com.aliyun.auth.credentials.provider.StaticCredentialProvider;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author wangyonggang
 * @date 2023/6/8
 * @description
 */
@Data
@Configuration
@Slf4j
public class AliyunNotificationConfig {

    @Value("${aliyun.accessKeyId}")
    private String accessKeyId;

    @Value("${aliyun.accessKeySecret}")
    private String accessKeySecret;

    @Value("${aliyun.email.accountName}")
    private String accountName;

    @Value("${aliyun.sms.verifyTemplate}")
    private String verifyCodeSmsTemplate;

    private Integer addressType = 1;

    private String fromAlias = "TutorHero";

    private Boolean replyToAddress = false;

    @Bean
    public StaticCredentialProvider getStaticCredentialProvider() {
        return StaticCredentialProvider.create(Credential.builder()
                // Please ensure that the environment variables ALIBABA_CLOUD_ACCESS_KEY_ID and ALIBABA_CLOUD_ACCESS_KEY_SECRET are set.
                .accessKeyId(this.getAccessKeyId())
                .accessKeySecret(this.getAccessKeySecret())
                //.securityToken(System.getenv("ALIBABA_CLOUD_SECURITY_TOKEN")) // use STS token
                .build());
    }

    @Bean
    public com.aliyun.sdk.service.dysmsapi20170525.AsyncClient getSMSAsyncClient(StaticCredentialProvider provider) {
        return com.aliyun.sdk.service.dysmsapi20170525.AsyncClient.builder()
                .region("cn-hangzhou") // Region ID
                //.httpClient(httpClient) // Use the configured HttpClient, otherwise use the default HttpClient (Apache HttpClient)
                .credentialsProvider(provider)
                //.serviceConfiguration(Configuration.create()) // Service-level configuration
                // Client-level configuration rewrite, can set Endpoint, Http request parameters, etc.
                //.overrideConfiguration(
                //        ClientOverrideConfiguration.create()
                //                .setEndpointOverride("dm.aliyuncs.com")
                //        //.setConnectTimeout(Duration.ofSeconds(30))
                //)
                .build();
    }

    @Bean
    public com.aliyun.sdk.service.dm20151123.AsyncClient getEMailAsyncClient(StaticCredentialProvider provider) {
        return com.aliyun.sdk.service.dm20151123.AsyncClient.builder()
                .region("cn-hangzhou") // Region ID
                //.httpClient(httpClient) // Use the configured HttpClient, otherwise use the default HttpClient (Apache HttpClient)
                .credentialsProvider(provider)
                //.serviceConfiguration(Configuration.create()) // Service-level configuration
                // Client-level configuration rewrite, can set Endpoint, Http request parameters, etc.
                //.overrideConfiguration(
                //        ClientOverrideConfiguration.create()
                //                .setEndpointOverride("dm.aliyuncs.com")
                //        //.setConnectTimeout(Duration.ofSeconds(30))
                //)
                .build();
    }



}
