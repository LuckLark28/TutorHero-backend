package com.seahigh.tutorheroes.payment.controller.feign;

import com.seahigh.tutorheroes.payment.VO.wallet.WalletAccountVO;
import com.seahigh.tutorheroes.payment.service.wallet.WalletAccountService;
import com.seahigh.tutorheroes.remote.payment.feign.WalletFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigDecimal;

@RestController
@Slf4j
public class WalletFeignController implements WalletFeignClient {
    @Resource
    private WalletAccountService walletAccountService;

    @Override
    public String addTutorIncomeToWalletCoolingOff(Long orderId, BigDecimal amount, Long userId) {
        return walletAccountService.addTutorIncomeToWalletCoolingOff(orderId, amount, userId);
    }

    @Override
    public String addOrderRefund(Long orderId, BigDecimal amount, Long userId) {
        return walletAccountService.addOrderRefund(orderId, amount, userId);
    }

    @Override
    public BigDecimal getWalletBalance(Long userId) {
        WalletAccountVO balance = walletAccountService.getBalance(userId);
        log.info("getWalletBalance: {}", balance);
        return balance.getBalance();
    }
}
