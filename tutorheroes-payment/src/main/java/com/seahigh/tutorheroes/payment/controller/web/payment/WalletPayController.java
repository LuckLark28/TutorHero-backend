package com.seahigh.tutorheroes.payment.controller.web.payment;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.payment.DTO.PaymentQueryDTO;
import com.seahigh.tutorheroes.payment.VO.PaymentVO;
import com.seahigh.tutorheroes.payment.VO.wallet.WalletAccountVO;
import com.seahigh.tutorheroes.payment.model.wallet.WalletAccount;
import com.seahigh.tutorheroes.payment.service.payment.PaymentService;
import com.seahigh.tutorheroes.payment.service.wallet.WalletAccountService;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/6/25
 * @description
 */
@RestController
@RequestMapping("/wallet")
@Slf4j
public class WalletPayController {
    @Resource
    private PaymentService paymentService;
    @Resource
    private WalletAccountService walletAccountService;

    @PostMapping("/pay")
    public ServerResponseEntity<String> walletBalancePay(@RequestParam Long orderId) {
        return ServerResponseEntity.success(walletAccountService.balancePay(orderId));
    }

    @PostMapping("/demand-pay")
    public ServerResponseEntity<String> walletBalancePayDemand(@RequestParam Long demandId) {
        return ServerResponseEntity.success(walletAccountService.balancePayDemand(demandId));
    }

    @GetMapping("/bill-list")
    public ServerResponseEntity<PageVO<PaymentVO>> getBillList(@Valid PageDTO pageDTO, PaymentQueryDTO paymentQueryDTO) {
        paymentQueryDTO.setUserId(AuthUserContext.get().getId());
        return ServerResponseEntity.success(paymentService.getBillList(pageDTO, paymentQueryDTO));
    }

    @PostMapping("/top-up")
    public ServerResponseEntity<Long> walletTopUp(@RequestParam BigDecimal amount) {
        return ServerResponseEntity.success(paymentService.walletTopUp(amount, AuthUserContext.get().getId()));
    }

    @PutMapping("/cancel-pop-up")
    public ServerResponseEntity<String> cancelPopUp(@RequestParam Long topUpOrderId) {
        log.info("cancelPopUp: topUpOrderId={}", topUpOrderId);
        return ServerResponseEntity.success(paymentService.cancelPopUp(topUpOrderId));
    }

    @GetMapping(value="top-up-status")
    public ServerResponseEntity<Boolean> queryTopUp(@RequestParam Long topUpOrderId) {
        return ServerResponseEntity.success(paymentService.queryTopUpStatus(topUpOrderId));
    }

    @GetMapping
    public ServerResponseEntity<WalletAccountVO> getWallet() {
        return ServerResponseEntity.success(walletAccountService.getBalance(AuthUserContext.get().getId()));
    }

    @PostMapping("/withdraw")
    public ServerResponseEntity<String> withdrawBalance(@RequestParam BigDecimal amount) {
        return ServerResponseEntity.success(walletAccountService.withdrawBalance(amount, AuthUserContext.get().getId()));
    }
}
