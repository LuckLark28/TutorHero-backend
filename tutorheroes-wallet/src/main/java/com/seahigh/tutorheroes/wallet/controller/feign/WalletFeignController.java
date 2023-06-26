package com.seahigh.tutorheroes.wallet.controller.feign;

import com.seahigh.tutorheroes.remote.wallet.feign.WalletFeignClient;
import com.seahigh.tutorheroes.wallet.service.WalletAccountService;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigDecimal;

@RestController
public class WalletFeignController implements WalletFeignClient {
    @Resource
    private WalletAccountService walletAccountService;

    @Override
    public String addTutorIncomeToWallet(BigDecimal amount, Long userId) {
        return walletAccountService.addTutorIncomeToWallet(amount, userId);
    }

    @Override
    public String subtractSpendOnOrder(BigDecimal amount, Long userId) {
        return walletAccountService.spendOnOrder(amount, userId);
    }

    @Override
    public String addOrderRefund(BigDecimal amount, Long userId) {
        return walletAccountService.addOrderRefund(amount, userId);
    }

    @Override
    public BigDecimal getWalletBalance(Long userId) {
        return walletAccountService.getBalance(userId).getBalance();
    }
}
