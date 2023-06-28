package com.seahigh.tutorheroes.remote.wallet.feign;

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
@FeignClient(value = "tutorheroes-wallet",contextId = "wallet")
public interface WalletFeignClient {
    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/add-tutor-income")
    String addTutorIncomeToWallet(@RequestParam("amount") BigDecimal amount, @RequestParam("userId") Long userId);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/subtract-spend-on-order")
    String subtractSpendOnOrder(@RequestParam("amount") BigDecimal amount, @RequestParam("userId") Long userId);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/add-order-refund")
    String addOrderRefund(@RequestParam("amount") BigDecimal amount, @RequestParam("userId") Long userId);

    @GetMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/balance")
    BigDecimal getWalletBalance(@RequestParam("userId") Long userId);

    @GetMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/top-up")
    String addTopUp(@RequestParam("amount") BigDecimal amount, @RequestParam("userId") Long userId);
}
