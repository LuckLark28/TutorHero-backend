package com.seahigh.tutorheroes.payment.access.payment;

import com.seahigh.tutorheroes.payment.access.mapper.payment.AlipayPaymentMapper;
import com.seahigh.tutorheroes.payment.model.payment.AlipayPayment;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/5/19
 * @description
 */
@Repository
public class AlipayAccess {

    @Resource
    private AlipayPaymentMapper alipayPaymentMapper;

    public AlipayPayment createNewPayment(AlipayPayment alipayPayment) {
        alipayPaymentMapper.insert(alipayPayment);
        return alipayPayment;
    }
}
