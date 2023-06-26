package com.seahigh.tutorheroes.payment.controller;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.payment.service.PaymentService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/6/25
 * @description
 */
@RestController
@RequestMapping("/wallet")
public class WalletPayController {
    @Resource
    private PaymentService paymentService;
    @PostMapping
    public ServerResponseEntity<String> walletBalancePay(@RequestParam Long orderId) {
        return ServerResponseEntity.success(paymentService.walletBalancePay(orderId));
    }
}
