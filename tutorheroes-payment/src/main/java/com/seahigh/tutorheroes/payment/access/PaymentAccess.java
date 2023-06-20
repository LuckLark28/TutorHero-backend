package com.seahigh.tutorheroes.payment.access;

import com.seahigh.tutorheroes.payment.access.mapper.PaymentMapper;
import com.seahigh.tutorheroes.payment.model.Payment;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/5/19
 * @description
 */
@Repository
public class PaymentAccess {
    @Resource
    private PaymentMapper paymentMapper;

    public Payment createNewPayment(Payment payment) {
        paymentMapper.insert(payment);
        return payment;
    }
}
