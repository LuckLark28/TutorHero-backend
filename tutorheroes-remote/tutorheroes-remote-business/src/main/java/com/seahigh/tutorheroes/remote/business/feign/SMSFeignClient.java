package com.seahigh.tutorheroes.remote.business.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

import static com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX;

/**
 * @author wangyonggang
 * @date 2023/6/8
 * @description
 */
@FeignClient(value = "tutorheroes-business",contextId = "sms")
public interface SMSFeignClient {
    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/single-sms")
    String sendSingleSMS();
}
