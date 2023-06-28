package com.seahigh.tutorheroes.payment.access.payment;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.database.util.PageUtil;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.payment.DTO.PaymentQueryDTO;
import com.seahigh.tutorheroes.payment.access.mapper.payment.PaymentMapper;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentTypeEnum;
import com.seahigh.tutorheroes.remote.payment.model.Payment;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/19
 * @description
 */
@Repository
public class PaymentAccess {
    @Resource
    private PaymentMapper paymentMapper;

    private final BaseQueryWrapperFactory<Payment> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    private final PageUtil<Payment, PaymentQueryDTO> pageUtil = new PageUtil<>();

    public Payment create(Payment payment) {
        paymentMapper.insert(payment);
        return payment;
    }

    public Page<Payment> retrievePaymentPage(PageDTO pageDTO, PaymentQueryDTO paymentQueryDTO) {
        QueryWrapper<Payment> paymentQueryWrapper = pageUtil.retrievePage(pageDTO, paymentQueryDTO);
        Page<Payment> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());
        paymentQueryWrapper.orderByDesc("time_created");
        return paymentMapper.selectPage(page, paymentQueryWrapper);
    }

    public Payment retrieveById(Long paymentId) {
        return paymentMapper.selectById(paymentId);
    }

    public List<Payment> retrievePayment(Long orderId, PaymentTypeEnum paymentTypeEnum) {
        QueryWrapper<Payment> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("order_id", orderId);
        queryWrapper.eq("payment_type", paymentTypeEnum.getValue());

        return paymentMapper.selectList(queryWrapper);
    }

    public boolean updateTopUpPayment(Payment payment) {
        return paymentMapper.updateById(payment) > 0;
    }

    public boolean deletePayment(Long paymentId) {
        Payment payment = new Payment();
        payment.setId(paymentId);
        payment.setTimeDeleted(TimeUtils.now());
        return paymentMapper.updateById(payment) > 0;
    }
}
