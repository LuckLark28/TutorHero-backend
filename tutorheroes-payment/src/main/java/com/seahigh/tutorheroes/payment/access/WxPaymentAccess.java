package com.seahigh.tutorheroes.payment.access;

import com.seahigh.tutorheroes.payment.access.mapper.WxPaymentMapper;
import com.seahigh.tutorheroes.payment.model.WxPayment;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/6/8
 * @description
 */
@Repository
public class WxPaymentAccess {
    @Resource
    private WxPaymentMapper wxPaymentMapper;

    public void create(WxPayment wxPayment) {
        wxPaymentMapper.insert(wxPayment);
    }
}
