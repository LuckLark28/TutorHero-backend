package com.seahigh.tutorheroes.wallet.controller.backstage;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.wallet.VO.WalletAccountVO;
import com.seahigh.tutorheroes.wallet.service.WalletAccountService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/6/26
 * @description
 */
@RestController("BackstageWalletController")
@RequestMapping("/backstage")
public class WalletController {
    @Resource
    private WalletAccountService walletAccountService;

    @GetMapping
    public ServerResponseEntity<WalletAccountVO> getWallet(@RequestParam Long userId) {
        return ServerResponseEntity.success(walletAccountService.getBalance(userId));
    }
}
