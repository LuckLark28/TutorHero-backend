package com.seahigh.tutorheroes.payment.controller.web;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.payment.DTO.PaymentQueryDTO;
import com.seahigh.tutorheroes.payment.VO.PaymentVO;
import com.seahigh.tutorheroes.payment.service.PaymentService;
import com.seahigh.tutorheroes.remote.payment.model.Payment;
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

    @GetMapping("/bill-list")
    public ServerResponseEntity<PageVO<PaymentVO>> getBillList(@Valid PageDTO pageDTO, PaymentQueryDTO paymentQueryDTO) {
        return ServerResponseEntity.success(paymentService.getBillList(pageDTO, paymentQueryDTO));
    }

    @PostMapping
    public ServerResponseEntity<String> walletBalancePay(@RequestParam Long orderId) {
        return ServerResponseEntity.success(paymentService.walletBalancePay(orderId));
    }

    @PostMapping("/top-up")
    public ServerResponseEntity<String> walletTopUp(@RequestParam BigDecimal amount) {
        return ServerResponseEntity.success(paymentService.walletTopUp(amount, AuthUserContext.get().getId()));
    }

    @PutMapping("/cancel-pop-up")
    public ServerResponseEntity<String> cancelPopUp(@RequestParam Long paymentId) {
        log.info("cancelPopUp: paymentId={}", paymentId);
        return ServerResponseEntity.success(paymentService.cancelPopUp(paymentId));
    }
}
