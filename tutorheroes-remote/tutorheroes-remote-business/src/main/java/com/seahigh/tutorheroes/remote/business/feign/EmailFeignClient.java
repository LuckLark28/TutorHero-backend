package com.seahigh.tutorheroes.remote.business.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.business.DTO.emailNotification.DemandInvitationDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;

import java.util.List;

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

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/new-demand")
    ServerResponseEntity<String> sendNewDemandEmail(@RequestBody DemandInvitationDTO newDemandDTO);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/order-delivered-email")
    String sendOrderDeliveredEmail(@RequestBody EmailDTO emailDTO);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/new-bid-email")
    String sendNewBidNotification(@RequestBody EmailDTO emailDTO);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/order-paid-email")
    String sendOrderPaidEmail(@RequestBody EmailDTO emailDTO);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/order-finish-email")
    ServerResponseEntity<String> sendOrderFinishEmail(@RequestBody EmailDTO emailDTO);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/after-cooling-off-email")
    ServerResponseEntity<String> sendAfterCoolingOffEmail(@RequestBody EmailDTO emailDTO);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/withdraw-success-email")
    ServerResponseEntity<String> sendWithdrawSuccessEmail(@RequestBody EmailDTO emailDTO);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/order-cancel-email")
    ServerResponseEntity<String> sendOrderCancelEmail(@RequestBody EmailDTO emailDTO);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/order-revision-email")
    ServerResponseEntity<String> sendOrderRevisionEmail(@RequestBody EmailDTO emailDTO);

}
