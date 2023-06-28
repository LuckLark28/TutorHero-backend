package com.seahigh.tutorheroes.payment.controller.web.wallet;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.payment.VO.wallet.WalletAccountVO;
import com.seahigh.tutorheroes.payment.service.wallet.WalletAccountService;
import com.seahigh.tutorheroes.security.AuthUserContext;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/6/25
 * @description
 */
@RestController
@RequestMapping("/wallet")
public class WalletController {
    @Resource
    private WalletAccountService walletAccountService;

    @GetMapping
    public ServerResponseEntity<WalletAccountVO> getWallet() {
        return ServerResponseEntity.success(walletAccountService.getBalance(AuthUserContext.get().getId()));
    }

    @PostMapping("pay")
    public ServerResponseEntity<String> walletBalancePay(@RequestParam Long orderId) {
        return ServerResponseEntity.success(walletAccountService.balancePay(orderId));
    }

    @PostMapping("/withdraw")
    public ServerResponseEntity<String> withdrawBalance(@RequestParam BigDecimal amount) {
        return ServerResponseEntity.success(walletAccountService.withdrawBalance(amount, AuthUserContext.get().getId()));
    }

}
