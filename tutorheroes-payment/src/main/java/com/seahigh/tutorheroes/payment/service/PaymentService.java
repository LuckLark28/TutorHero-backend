package com.seahigh.tutorheroes.payment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.payment.DTO.PaymentQueryDTO;
import com.seahigh.tutorheroes.payment.access.PaymentAccess;
import com.seahigh.tutorheroes.payment.util.PaymentUtil;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentTypeEnum;
import com.seahigh.tutorheroes.remote.payment.model.Payment;
import com.seahigh.tutorheroes.remote.wallet.feign.WalletFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;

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
    private WalletFeignClient walletFeignClient;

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

    public String walletBalancePay(Long orderId) {
        // 拿到订单信息
        OrderBasicInfoVO orderBasicInfo = orderFeignClient.getOrderBasicInfo(orderId);
        if (orderBasicInfo == null) {
            // TODO 报警
            throw new TutorHeroesException("订单不存在");
        } else if (!orderBasicInfo.getCustomerId().equals(AuthUserContext.get().getId())) {
            throw new TutorHeroesException("订单异常！");
        }
        BigDecimal priceToPay = paymentUtil.getFinalPriceToPay(orderBasicInfo, false);
        return walletFeignClient.subtractSpendOnOrder(priceToPay, AuthUserContext.get().getId());
    }

    public PageVO<Payment> getBillList(PageDTO pageDTO, PaymentQueryDTO paymentQueryDTO) {
        Page<Payment> page = paymentAccess.retrievePaymentPage(pageDTO, paymentQueryDTO);
        PageVO<Payment> pageVO = new PageVO<>();
        pageVO.setCurrent(page.getCurrent());
        pageVO.setTotal(page.getTotal());
        pageVO.setList(page.getRecords());
        return pageVO;
    }
}
