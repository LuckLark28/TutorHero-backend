package com.seahigh.tutorheroes.payment.service.payment;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.payment.DTO.PaymentQueryDTO;
import com.seahigh.tutorheroes.payment.VO.PaymentVO;
import com.seahigh.tutorheroes.payment.access.payment.PaymentAccess;
import com.seahigh.tutorheroes.payment.access.wallet.TopUpOrderAccess;
import com.seahigh.tutorheroes.payment.constant.wallet.TopUpOrderStatusEnum;
import com.seahigh.tutorheroes.payment.model.wallet.TopUpOrder;
import com.seahigh.tutorheroes.payment.task.TaskEnum;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.business.feign.EmailFeignClient;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentMethodEnum;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentTypeEnum;
import com.seahigh.tutorheroes.remote.payment.model.Payment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/25
 * @description
 */
@Service
@Slf4j
public class PaymentService {
    @Resource
    private PaymentAccess paymentAccess;
    @Resource
    private TopUpOrderAccess topUpOrderAccess;
    @Resource
    private EmailFeignClient emailFeignClient;

    public PageVO<PaymentVO> getBillList(PageDTO pageDTO, PaymentQueryDTO paymentQueryDTO) {
        log.info("PaymentService#getBillList, pageDTO: {}, paymentQueryDTO: {}", pageDTO, paymentQueryDTO);
        Page<Payment> page = paymentAccess.retrievePaymentPage(pageDTO, paymentQueryDTO);
        log.info("数据库结果: {}", page);
        PageVO<PaymentVO> pageVO = new PageVO<>();
        pageVO.setCurrent(page.getCurrent());
        pageVO.setTotal(page.getTotal());
        List<PaymentVO> paymentVOList = new ArrayList<>();
        for (Payment record : page.getRecords()) {
            PaymentVO paymentVO = BeanUtil.copyProperties(record, PaymentVO.class);
            paymentVO.setPaymentType(PaymentTypeEnum.getByValue(record.getPaymentType()).getName());
            paymentVO.setPaymentMethod(PaymentMethodEnum.getByValue(record.getPaymentMethod()).getName());
            if (PaymentTypeEnum.isIncome(record.getPaymentType())) {
                paymentVO.setTotalAmount("+" + record.getTotalAmount());
            } else {
                paymentVO.setTotalAmount("-" + record.getTotalAmount());
            }
            paymentVOList.add(paymentVO);
        }
        pageVO.setList(paymentVOList);

        return pageVO;
    }

    public Long walletTopUp(BigDecimal amount, Long userId) {
        log.info("PaymentService#walletTopUp, amount: {}, userId: {}", amount, userId);
        TopUpOrder topUpOrder = new TopUpOrder();
        topUpOrder.setUserId(userId);
        topUpOrder.setAmount(amount);
        topUpOrderAccess.create(topUpOrder);

        // 10 分钟后失效
        RedisUtil.addZSet(TaskEnum.TOP_UP_CHECK.getKey(), String.valueOf(topUpOrder.getId()), TimeUtils.now() + 10 * 60);
        return topUpOrder.getId();
    }

    public String cancelPopUp(Long topUpOrderId) {
        log.info("PaymentService#cancelTopUp, topUpOrderId: {}", topUpOrderId);
        TopUpOrder topUpOrder = topUpOrderAccess.retrieveById(topUpOrderId);
        if (topUpOrder == null) {
            throw new TutorHeroesException("充值订单不存在");
        } else if (!topUpOrder.getStatus().equals(TopUpOrderStatusEnum.WAIT_PAY.getValue())) {
            throw new TutorHeroesException("充值订单已支付，不可取消");
        }
        topUpOrder.setStatus(TopUpOrderStatusEnum.PAY_SUCCESS.getValue());
        topUpOrderAccess.updateTopUpOrderStatus(topUpOrderId, TopUpOrderStatusEnum.PAY_SUCCESS);
        return "OK";
    }

    public Boolean queryTopUpStatus(Long topUpOrderId) {
        TopUpOrder topUpOrder = topUpOrderAccess.retrieveById(topUpOrderId);
        return topUpOrder.getStatus().equals(TopUpOrderStatusEnum.PAY_SUCCESS.getValue());
    }

    public void confirmWithdrawPaid(Long paymentId) {
        log.info("PaymentService#confirmWithdrawPaid, paymentId: {}", paymentId);
        Payment payment = paymentAccess.retrieveById(paymentId);
        if (payment == null) {
            throw new TutorHeroesException("账单不存在");
        } else if (!payment.getPaymentType().equals(PaymentTypeEnum.WITHDRAW.getValue())) {
            throw new TutorHeroesException("账单类型不正确");
        } else if (payment.getReceiptAmount().compareTo(BigDecimal.ZERO) != 0) {
            throw new TutorHeroesException("账单已支付");
        }
        payment.setReceiptAmount(payment.getTotalAmount());
        paymentAccess.updatePayment(payment);

        EmailDTO emailDTO = new EmailDTO();
        emailDTO.setContent(StrUtil.format("{}-{}", payment.getUserId(), payment.getTotalAmount()));
        emailFeignClient.sendWithdrawSuccessEmail(emailDTO);
    }
}
