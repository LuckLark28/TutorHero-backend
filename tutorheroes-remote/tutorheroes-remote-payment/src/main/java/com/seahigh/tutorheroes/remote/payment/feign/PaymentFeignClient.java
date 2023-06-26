package com.seahigh.tutorheroes.remote.payment.feign;

import com.seahigh.tutorheroes.remote.payment.model.Payment;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

import static com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX;

/**
 * @author wangyonggang
 * @date 2023/6/25
 * @description
 */
@FeignClient(value = "tutorheroes-payment",contextId = "payment")
public interface PaymentFeignClient {
    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/tutor-income")
    String addTutorIncome(@Valid @RequestBody Payment payment);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/withdraw")
    String withdrawFromWallet(@Valid @RequestBody Payment payment);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/spend")
    String spendOnOrder(@Valid @RequestBody Payment payment);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/refund")
    String orderRefund(@Valid @RequestBody Payment payment);
}
