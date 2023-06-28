package com.seahigh.tutorheroes.payment.controller.backstage;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.payment.DTO.PaymentQueryDTO;
import com.seahigh.tutorheroes.payment.VO.PaymentVO;
import com.seahigh.tutorheroes.payment.service.payment.PaymentService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author wangyonggang
 * @date 2023/6/28
 * @description
 */
@RestController("BackstagePaymentController")
@RequestMapping("/backstage/payment")
public class PaymentController {
    @Resource
    private PaymentService paymentService;

    @PutMapping("/confirm-withdraw-paid")
    public ServerResponseEntity<String> confirmWithdrawPaid(@RequestParam Long paymentId) {
        return ServerResponseEntity.success(paymentService.confirmWithdrawPaid(paymentId));
    }

    @GetMapping("/payment-page")
    public ServerResponseEntity<PageVO<PaymentVO>> getPaymentPage(@Valid PageDTO pageDTO, PaymentQueryDTO paymentQueryDTO) {
        return ServerResponseEntity.success(paymentService.getBillList(pageDTO, paymentQueryDTO));
    }
}
