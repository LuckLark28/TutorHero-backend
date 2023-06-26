package com.seahigh.tutorheroes.wallet.controller.web;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.wallet.VO.WalletAccountVO;
import com.seahigh.tutorheroes.wallet.service.WalletAccountService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/6/25
 * @description
 */
@RestController
public class WalletController {
    @Resource
    private WalletAccountService walletAccountService;

    @PostMapping("/withdraw")
    public String withdrawBalance(@RequestBody BigDecimal amount) {
        return walletAccountService.withdrawBalance(amount, AuthUserContext.get().getId());
    }

    @GetMapping
    public ServerResponseEntity<WalletAccountVO> getWallet() {
        return ServerResponseEntity.success(walletAccountService.getBalance(AuthUserContext.get().getId()));
    }

}
