package com.seahigh.tutorheroes.business.controller.feign;

import com.aliyun.auth.credentials.Credential;
import com.aliyun.auth.credentials.provider.StaticCredentialProvider;
import com.aliyun.sdk.service.dm20151123.models.*;
import com.aliyun.sdk.service.dm20151123.*;
import com.seahigh.tutorheroes.business.config.EmailServerConfig;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.business.feign.EmailFeignClient;
import darabonba.core.client.ClientOverrideConfiguration;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.concurrent.CompletableFuture;

/**
 * @author wangyonggang
 * @date 2023/6/8
 * @description
 */
@RestController
@Slf4j
public class EmailFeignController implements EmailFeignClient {
    @Resource
    EmailServerConfig emailServerConfig;

    /**
     * API 文档 <a href="https://help.aliyun.com/document_detail/29459.html?spm=a2c4g.29458.0.0.378d41faJMFOA5">...</a>
     * @param emailDTO 邮件信息
     * @return 发送结果
     */
    @Override
    @SneakyThrows
    public String sendSingleEmail(EmailDTO emailDTO) {
        log.info("in param: {}", emailDTO);
        log.info("emailServerConfig: {}", emailServerConfig);
//         Configure Credentials authentication information, including ak, secret, token
        StaticCredentialProvider provider = StaticCredentialProvider.create(Credential.builder()
                // Please ensure that the environment variables ALIBABA_CLOUD_ACCESS_KEY_ID and ALIBABA_CLOUD_ACCESS_KEY_SECRET are set.
                .accessKeyId(emailServerConfig.getAccessKeyId())
                .accessKeySecret(emailServerConfig.getAccessKeySecret())
                //.securityToken(System.getenv("ALIBABA_CLOUD_SECURITY_TOKEN")) // use STS token
                .build());

        // Configure the Client
        try (AsyncClient client = AsyncClient.builder()
                .region("cn-hangzhou") // Region ID
                //.httpClient(httpClient) // Use the configured HttpClient, otherwise use the default HttpClient (Apache HttpClient)
                .credentialsProvider(provider)
                //.serviceConfiguration(Configuration.create()) // Service-level configuration
                // Client-level configuration rewrite, can set Endpoint, Http request parameters, etc.
                .overrideConfiguration(
                        ClientOverrideConfiguration.create()
                                .setEndpointOverride("dm.aliyuncs.com")
                        //.setConnectTimeout(Duration.ofSeconds(30))
                )
                .build()) {

            // Region ID
            //.httpClient(httpClient) // Use the configured HttpClient, otherwise use the default HttpClient (Apache HttpClient)
            //.serviceConfiguration(Configuration.create()) // Service-level configuration
            // Client-level configuration rewrite, can set Endpoint, Http request parameters, etc.
            //.setConnectTimeout(Duration.ofSeconds(30))

            // Parameter settings for API request
            SingleSendMailRequest singleSendMailRequest = SingleSendMailRequest.builder()
                    .accountName(emailServerConfig.getAccountName())
                    .addressType(emailServerConfig.getAddressType())
                    .toAddress(emailDTO.getEmailTo())
                    .subject(emailDTO.getSubject())
                    .htmlBody(emailDTO.getContent())
                    .fromAlias(emailServerConfig.getFromAlias())
                    .clickTrace(emailDTO.getOpenTrace() ? "1" : "0")
                    .replyToAddress(false)
                    // Request-level configuration rewrite, can set Http request parameters, etc.
                    // .requestConfiguration(RequestConfiguration.create().setHttpHeaders(new HttpHeaders()))
                    .build();

            // Asynchronously get the return value of the API request
            CompletableFuture<SingleSendMailResponse> response = client.singleSendMail(singleSendMailRequest);
            // Synchronously get the return value of the API request
            SingleSendMailResponse resp = response.get();
        }

        return "OK!";
    }
}
