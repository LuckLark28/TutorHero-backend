package com.seahigh.tutorheroes.remote.payment.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

import static com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX;

/**
 * @author wangyonggang
 * @date 2023/6/25
 * @description
 */
@FeignClient(value = "tutorheroes-payment",contextId = "wallet")
public interface WalletFeignClient {
    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/add-tutor-income")
    ServerResponseEntity<Void> addTutorIncomeToWalletCoolingOff(@RequestParam("orderId") Long orderId, @RequestParam("amount") BigDecimal amount, @RequestParam("userId") Long userId);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/add-order-refund")
    ServerResponseEntity<Void> addOrderRefund(@RequestParam("orderId") Long orderId, @RequestParam("amount") BigDecimal amount, @RequestParam("userId") Long userId);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/create-account")
    ServerResponseEntity<Void> createWalletAccount(@RequestParam("userId") Long userId);
}
