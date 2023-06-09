package com.seahigh.tutorheroes.business.controller.feign;

import com.aliyun.sdk.service.dm20151123.models.*;
import com.aliyun.sdk.service.dm20151123.*;
import com.seahigh.tutorheroes.business.config.AliyunNotificationConfig;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.business.feign.EmailFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/6/8
 * @description
 */
@RestController
@Slf4j
public class EmailFeignController implements EmailFeignClient {
    @Resource
    private AliyunNotificationConfig emailServerConfig;
    @Resource
    private AsyncClient client;

    /**
     * <a href="https://help.aliyun.com/document_detail/29459.html?spm=a2c4g.29458.0.0.378d41faJMFOA5">API 文档</a>
     * @param emailDTO 邮件信息
     * @return 发送结果
     */
    @Override
    public String sendSingleEmail(EmailDTO emailDTO) {
        log.info("in param: {}", emailDTO);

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
        client.singleSendMail(singleSendMailRequest);

        return "OK!";
    }
}
