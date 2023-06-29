package com.seahigh.tutorheroes.payment.service.payment;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.nacos.common.utils.UuidUtils;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.cache.constant.CacheNames;
import com.seahigh.tutorheroes.common.cache.constant.PaymentCacheNames;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.utils.IUUIDUtil;
import com.seahigh.tutorheroes.payment.DTO.PaymentQueryDTO;
import com.seahigh.tutorheroes.payment.VO.PaymentVO;
import com.seahigh.tutorheroes.payment.access.payment.PaymentAccess;
import com.seahigh.tutorheroes.payment.service.wallet.WalletAccountService;
import com.seahigh.tutorheroes.payment.util.PaymentUtil;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentTypeEnum;
import com.seahigh.tutorheroes.remote.payment.model.Payment;
import com.seahigh.tutorheroes.security.AuthUserContext;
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
    private OrderFeignClient orderFeignClient;
    @Resource
    private PaymentUtil paymentUtil;
    @Resource
    private WalletAccountService walletAccountService;
//    @Resource
//    private WalletFeignClient walletFeignClient;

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
        payment.setPaymentType(PaymentTypeEnum.WALLET_PAY.getValue());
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

    public String walletTopUp(BigDecimal amount, Long userId) {
        // 10 分钟支付有效期, 如果有重复调用，则会被覆盖
//        RedisUtil.set(PaymentCacheNames.TOP_UP.getName() + CacheNames.UNION + userId + CacheNames.UNION_KEY + IUUIDUtil.generateUUID(), amount.toString(), 60 * 10);

        Payment payment = new Payment();
        payment.setTotalAmount(amount);
        payment.setReceiptAmount(amount);
        payment.setUserId(userId);
        payment.setPaymentType(PaymentTypeEnum.TOP_UP.getValue());
        paymentAccess.create(payment);

        return payment.getId().toString();
    }

    public String cancelPopUp(Long paymentId) {
        if(!paymentAccess.deletePayment(paymentId)) {
            throw new TutorHeroesException("取消失败");
        }
        return "OK";
    }

    public String confirmWithdrawPaid(Long paymentId) {
        Payment payment = paymentAccess.retrieveById(paymentId);
        if (payment == null) {
            throw new TutorHeroesException("账单不存在");
        } else if (!payment.getPaymentType().equals(PaymentTypeEnum.WITHDRAW.getValue())) {
            throw new TutorHeroesException("账单类型不正确");
        }
        payment.setReceiptAmount(payment.getTotalAmount());
        paymentAccess.updateTopUpPayment(payment);
        return "OK";
    }

    public PaymentVO getPayment(Long paymentId) {
        Payment payment = paymentAccess.retrieveById(paymentId);
        PaymentVO paymentVO = BeanUtil.copyProperties(payment, PaymentVO.class);
        paymentVO.setPaymentType(PaymentTypeEnum.getByValue(payment.getPaymentType()).getName());
        return paymentVO;
    }

}
