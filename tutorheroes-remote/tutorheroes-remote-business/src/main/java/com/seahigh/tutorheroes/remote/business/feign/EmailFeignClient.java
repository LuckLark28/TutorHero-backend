package com.seahigh.tutorheroes.remote.business.feign;

import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

import static com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX;

/**
 * @author wangyonggang
 * @date 2023/6/8
 * @description
 */
@FeignClient(value = "tutorheroes-business",contextId = "email")
public interface EmailFeignClient {
    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/single-email")
    String sendSingleEmail(@Valid @RequestBody EmailDTO emailDTO);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/verification-code")
    String sendVerificationCode(@Valid @RequestBody EmailDTO emailDTO);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/order-delivered-email")
    String sendOrderDeliveredEmail(@RequestBody EmailDTO emailDTO);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/new-bid-email")
    String sendNewBidNotification(@RequestBody EmailDTO emailDTO);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/order-paid-email")
    String sendOrderPaidEmail(@RequestBody EmailDTO emailDTO);

}
