package com.seahigh.tutorheroes.payment.controller.backstage;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.payment.DTO.PaymentQueryDTO;
import com.seahigh.tutorheroes.payment.VO.PaymentVO;
import com.seahigh.tutorheroes.payment.VO.wallet.WalletAccountVO;
import com.seahigh.tutorheroes.payment.service.wallet.WalletAccountService;
import com.seahigh.tutorheroes.remote.payment.model.Payment;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author wangyonggang
 * @date 2023/6/26
 * @description
 */
@RestController("BackstageWalletController")
@RequestMapping("/backstage/wallet")
public class WalletController {
    @Resource
    private WalletAccountService walletAccountService;

    @GetMapping
    public ServerResponseEntity<WalletAccountVO> getWallet(@RequestParam Long userId) {
        return ServerResponseEntity.success(walletAccountService.getBalance(userId));
    }
}
