package com.seahigh.tutorheroes.payment.controller.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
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
    public ServerResponseEntity<Void> addTutorIncomeToWalletCoolingOff(Long orderId, BigDecimal amount, Long userId) {
        walletAccountService.addTutorIncomeToWalletCoolingOff(orderId, amount, userId);
        return ServerResponseEntity.success();
    }

    @Override
    public ServerResponseEntity<Void> addOrderRefund(Long orderId, BigDecimal amount, Long userId) {
        walletAccountService.addOrderRefund(orderId, amount, userId);
        return ServerResponseEntity.success();
    }

    @Override
    public ServerResponseEntity<Void> createWalletAccount(Long userId) {
        walletAccountService.createWalletAccount(userId);
        return ServerResponseEntity.success();
    }
}
