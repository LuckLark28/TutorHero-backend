package com.seahigh.tutorheroes.payment.controller.feign;

import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.payment.service.payment.PaymentService;
import com.seahigh.tutorheroes.remote.payment.feign.PaymentFeignClient;
import com.seahigh.tutorheroes.remote.payment.model.Payment;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/6/25
 * @description
 */
@RestController
public class PaymentFeignController implements PaymentFeignClient {
    @Resource
    private PaymentService paymentService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String addTutorIncome(Payment payment) {
        if (payment.getOrderId() == null) {
            throw new TutorHeroesException("订单 id 不能为空");
        }
        return paymentService.addTutorIncome(payment);
    }

    @Override
    public String withdrawFromWallet(Payment payment) {
        if (payment.getTotalAmount() == null || payment.getTotalAmount().compareTo(BigDecimal.ZERO) == 0) {
            throw new TutorHeroesException("提现金额不能为空");
        }
        return paymentService.withdrawFromWallet(payment);
    }

    @Override
    public String spendOnOrder(Payment payment) {
        if (payment.getOrderId() == null) {
            throw new TutorHeroesException("订单 id 不能为空");
        }
        return paymentService.spendOnOrder(payment);
    }

    @Override
    public String orderRefund(Payment payment) {
        if (payment.getOrderId() == null) {
            throw new TutorHeroesException("订单 id 不能为空");
        }
        return paymentService.orderRefund(payment);
    }
}
