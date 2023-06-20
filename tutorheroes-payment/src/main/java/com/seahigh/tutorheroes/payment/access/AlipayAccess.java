package com.seahigh.tutorheroes.payment.access;

import com.seahigh.tutorheroes.payment.access.mapper.AlipayPaymentMapper;
import com.seahigh.tutorheroes.payment.access.mapper.PaymentMapper;
import com.seahigh.tutorheroes.payment.model.AlipayPayment;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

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
