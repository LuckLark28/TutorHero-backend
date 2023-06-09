package com.seahigh.tutorheroes.business.service;

import com.aliyun.sdk.service.dm20151123.AsyncClient;
import com.aliyun.sdk.service.dm20151123.models.SingleSendMailRequest;
import com.seahigh.tutorheroes.business.config.AliyunNotificationConfig;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/6/9
 * @description
 */
@Service
public class EmailService {
    @Resource
    private AliyunNotificationConfig emailServerConfig;
    @Resource
    private AsyncClient client;

    public String sendSingleEmail(EmailDTO emailDTO) {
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
        return "OK";
    }
}
