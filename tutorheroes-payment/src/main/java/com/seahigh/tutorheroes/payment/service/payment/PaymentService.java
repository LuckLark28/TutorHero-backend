package com.seahigh.tutorheroes.payment.service.payment;

import cn.hutool.core.bean.BeanUtil;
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
import com.seahigh.tutorheroes.remote.payment.constant.PaymentMethodEnum;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentTypeEnum;
import com.seahigh.tutorheroes.remote.payment.model.Payment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
public class PaymentService {
    @Resource
    private PaymentAccess paymentAccess;
    @Resource
    private TopUpOrderAccess topUpOrderAccess;

    @Transactional
    public String addTutorIncome(Payment payment) {
        payment.setPaymentType(PaymentTypeEnum.BILL_TO_WALLET.getValue());
        paymentAccess.create(payment);
        return "OK";
    }

    public String withdrawFromWallet(Payment payment) {
        // TODO 详细的支出逻辑
        payment.setPaymentType(PaymentTypeEnum.WITHDRAW.getValue());
        paymentAccess.create(payment);
        return "OK";
    }

    public String spendOnOrder(Payment payment) {
        payment.setPaymentType(PaymentTypeEnum.NEW_ORDER.getValue());
        payment.setPaymentMethod(PaymentMethodEnum.WALLET_PAY.getValue());
        paymentAccess.create(payment);
        return "OK";
    }

    public String orderRefund(Payment payment) {
        payment.setPaymentType(PaymentTypeEnum.REFUND_TO_WALLET.getValue());
        paymentAccess.create(payment);
        return "OK";
    }

    public PageVO<PaymentVO> getBillList(PageDTO pageDTO, PaymentQueryDTO paymentQueryDTO) {
        Page<Payment> page = paymentAccess.retrievePaymentPage(pageDTO, paymentQueryDTO);
        PageVO<PaymentVO> pageVO = new PageVO<>();
        pageVO.setCurrent(page.getCurrent());
        pageVO.setTotal(page.getTotal());
        List<PaymentVO> paymentVOList = new ArrayList<>();
        for (Payment record : page.getRecords()) {
            PaymentVO paymentVO = BeanUtil.copyProperties(record, PaymentVO.class);
            paymentVO.setPaymentType(PaymentTypeEnum.getByValue(record.getPaymentType()).getName());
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
        TopUpOrder topUpOrder = new TopUpOrder();
        topUpOrder.setUserId(userId);
        topUpOrder.setAmount(amount);
        topUpOrderAccess.create(topUpOrder);

        // 10 分钟后失效
        RedisUtil.addZSet(TaskEnum.TOP_UP_CHECK.getKey(), String.valueOf(topUpOrder.getId()), TimeUtils.now() + 10 * 60);
        return topUpOrder.getId();
    }

    public String cancelPopUp(Long topUpOrderId) {
        TopUpOrder topUpOrder = topUpOrderAccess.retrieveById(topUpOrderId);
        if (topUpOrder == null) {
            throw new TutorHeroesException("充值订单不存在");
        } else if (!topUpOrder.getStatus().equals(TopUpOrderStatusEnum.WAIT_PAY.getValue())) {
            throw new TutorHeroesException("充值订单已支付，不可取消");
        }
        topUpOrder.setStatus(TopUpOrderStatusEnum.PAY_SUCCESS.getValue());
        if (!topUpOrderAccess.updateTopUpOrderStatus(topUpOrderId, TopUpOrderStatusEnum.PAY_SUCCESS)) {
            throw new TutorHeroesException("取消充值订单失败");
        }
        return "OK";
    }

    public Boolean queryTopUpStatus(Long topUpOrderId) {
        TopUpOrder topUpOrder = topUpOrderAccess.retrieveById(topUpOrderId);
        return topUpOrder.getStatus().equals(TopUpOrderStatusEnum.PAY_SUCCESS.getValue());
    }

    public String confirmWithdrawPaid(Long paymentId) {
        Payment payment = paymentAccess.retrieveById(paymentId);
        if (payment == null) {
            throw new TutorHeroesException("账单不存在");
        } else if (!payment.getPaymentType().equals(PaymentTypeEnum.WITHDRAW.getValue())) {
            throw new TutorHeroesException("账单类型不正确");
        }
        payment.setReceiptAmount(payment.getTotalAmount());
        paymentAccess.updatePayment(payment);
        return "OK";
    }

    public PaymentVO getPayment(Long paymentId) {
        Payment payment = paymentAccess.retrieveById(paymentId);
        PaymentVO paymentVO = BeanUtil.copyProperties(payment, PaymentVO.class);
        paymentVO.setPaymentType(PaymentTypeEnum.getByValue(payment.getPaymentType()).getName());
        paymentVO.setPaymentMethod(PaymentMethodEnum.getByValue(payment.getPaymentMethod()).getName());
        return paymentVO;
    }

}
