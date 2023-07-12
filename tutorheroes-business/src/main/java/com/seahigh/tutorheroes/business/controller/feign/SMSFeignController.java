package com.seahigh.tutorheroes.business.controller.feign;

import com.aliyun.sdk.service.dysmsapi20170525.AsyncClient;
import com.aliyun.sdk.service.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.sdk.service.dysmsapi20170525.models.SendSmsResponse;
import com.google.gson.Gson;
import com.seahigh.tutorheroes.business.config.AliyunNotificationConfig;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.remote.business.DTO.SmsDTO;
import com.seahigh.tutorheroes.remote.business.feign.SMSFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * @author wangyonggang
 * @date 2023/6/9
 * @description
 */
@RestController
@Slf4j
public class SMSFeignController implements SMSFeignClient {
    @Resource
    private AsyncClient client;
    @Resource
    private AliyunNotificationConfig aliyunNotificationConfig;

    @Override
    public String sendVerificationCode(SmsDTO smsDTO) {
        // Parameter settings for API request
        SendSmsRequest sendSmsRequest = SendSmsRequest.builder()
                .phoneNumbers(smsDTO.getPhoneNumber())
                .signName("TutorHero")
                .templateCode(aliyunNotificationConfig.getVerifyCodeSmsTemplate())
                .templateParam(String.format("{\"code\":\"%s\"}", smsDTO.getCode()))
                // Request-level configuration rewrite, can set Http request parameters, etc.
                // .requestConfiguration(RequestConfiguration.create().setHttpHeaders(new HttpHeaders()))
                .build();
        // Asynchronously get the return value of the API request
        CompletableFuture<SendSmsResponse> response = client.sendSms(sendSmsRequest);
        // Synchronously get the return value of the API request
        try {
            SendSmsResponse resp = response.get();
            if (!"OK".equals(resp.getBody().getCode())) {
                // TODO 报警
                log.info(new Gson().toJson(resp));
            }
        } catch (InterruptedException | ExecutionException e) {
            throw new TutorHeroesException("发送短信失败");
        }
        return "OK";
    }
}
