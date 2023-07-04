package com.seahigh.tutorheroes.payment.util;

import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.payment.VO.wallet.WalletAccountVO;
import com.seahigh.tutorheroes.payment.access.payment.PaymentAccess;
import com.seahigh.tutorheroes.payment.access.wallet.TopUpOrderAccess;
import com.seahigh.tutorheroes.payment.constant.wallet.MagicValue;
import com.seahigh.tutorheroes.payment.constant.wallet.TopUpOrderStatusEnum;
import com.seahigh.tutorheroes.payment.model.wallet.TopUpOrder;
import com.seahigh.tutorheroes.payment.service.coupon.CouponService;
import com.seahigh.tutorheroes.payment.service.wallet.WalletAccountService;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.business.feign.EmailFeignClient;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentMethodEnum;
import com.seahigh.tutorheroes.remote.order.feign.DemandFeignClient;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import com.seahigh.tutorheroes.remote.order.model.Demand;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentTypeEnum;
import com.seahigh.tutorheroes.remote.payment.model.Payment;
import com.seahigh.tutorheroes.security.AuthUserContext;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/6/25
 * @description
 */
@Component
@Slf4j
public class PaymentUtil {
    @Resource
    private PaymentAccess paymentAccess;
    @Resource
    private OrderFeignClient orderFeignClient;
    @Resource
    private EmailFeignClient emailFeignClient;
    @Resource
    private WalletAccountService walletAccountService;
    @Resource
    private CouponService couponService;
    @Resource
    private TopUpOrderAccess topUpOrderAccess;
    @Resource
    private DemandFeignClient demandFeignClient;

    @GlobalTransactional
    @Transactional(rollbackFor = Exception.class)
    public void newOrderPayment(OrderBasicInfoVO orderBasicInfo, PaymentMethodEnum paymentMethodEnum, Long correspondingPaymentId, BigDecimal totalAmount, BigDecimal receiptAmount, BigDecimal invoiceAmount) {

        // 订单上应付金额 如果大于 支付宝/微信的收入金额，则说明有余额参与支付
        BigDecimal orderShouldPay = new BigDecimal(orderBasicInfo.getPrice()).add(new BigDecimal(orderBasicInfo.getServiceFee())).subtract(new BigDecimal(orderBasicInfo.getDiscountAmount()));
        if (orderShouldPay.compareTo(totalAmount) > 0) {
            walletAccountService.spendOnOrder(Long.valueOf(orderBasicInfo.getId()), orderShouldPay.subtract(totalAmount), orderBasicInfo.getCustomerId());
        }

        Long orderId = Long.valueOf(orderBasicInfo.getId());
        // 2， 插入 Payment 表
        Payment payment = new Payment();
        payment.setUserId(orderBasicInfo.getCustomerId());
        payment.setOrderId(orderId);
        payment.setPaymentMethod(paymentMethodEnum.getValue());
        payment.setPaymentType(PaymentTypeEnum.NEW_ORDER.getValue());
        payment.setPaymentId(correspondingPaymentId);
        payment.setTotalAmount(totalAmount);
        payment.setReceiptAmount(receiptAmount);
        payment.setInvoiceAmount(invoiceAmount);
        log.info("插入 payment 表: {}", payment);
        paymentAccess.create(payment);

        // 3. 修改订单状态
        orderFeignClient.orderPaid(orderId);

        // 4. 如果使用了券，把券消费掉
        if (new BigDecimal(orderBasicInfo.getDiscountAmount()).compareTo(BigDecimal.ZERO) != 0) {
            couponService.useCoupon(orderId);
        }

        // 5.发送通知给 tutor
        EmailDTO emailDTO = new EmailDTO();
        emailDTO.setContent(String.format("%s-%s-%s-%s", orderBasicInfo.getCustomerId(), orderBasicInfo.getTutorId(), orderId, orderBasicInfo.getPrice()));
        emailFeignClient.sendOrderPaidEmail(emailDTO);
    }

    @GlobalTransactional
    @Transactional(rollbackFor = Exception.class)
    public void newTopUpPayment(TopUpOrder topUpOrder, Long paymentId, PaymentMethodEnum paymentMethodEnum) {
        // 2. 插入 Payment 表
        Payment payment = new Payment();
        payment.setUserId(topUpOrder.getUserId());
        payment.setPaymentType(PaymentTypeEnum.TOP_UP.getValue());
        payment.setPaymentMethod(paymentMethodEnum.getValue());
        payment.setPaymentId(paymentId);
        payment.setTotalAmount(topUpOrder.getAmount());
        payment.setReceiptAmount(topUpOrder.getAmount());
        paymentAccess.create(payment);
        log.info("插入 payment 表: {}", payment);

        // 3. 修改 TopUpOrder
        if (topUpOrder.getId() != null) {
            topUpOrderAccess.updateTopUpOrderStatus(topUpOrder.getId(), TopUpOrderStatusEnum.PAY_SUCCESS);
        }

        // 3. 修改 wallet 余额
        walletAccountService.addTopUp(payment.getTotalAmount(), payment.getUserId());
    }

    @GlobalTransactional
    @Transactional(rollbackFor = Exception.class)
    public void newDemandPayment(Demand demand, Long paymentId, PaymentMethodEnum paymentMethodEnum) {
        // 2. 插入 Payment 表
        Payment payment = new Payment();
        payment.setUserId(demand.getUserId());
        payment.setPaymentType(PaymentTypeEnum.NEW_DEMAND.getValue());
        payment.setPaymentMethod(paymentMethodEnum.getValue());
        payment.setPaymentId(paymentId);
        payment.setTotalAmount(MagicValue.MORE_DEMAND_PRICE);
        payment.setReceiptAmount(MagicValue.MORE_DEMAND_PRICE);
        paymentAccess.create(payment);
        log.info("插入 payment 表: {}", payment);

        // 3. 修改 demand 状态
        demandFeignClient.updateDemandPaid(demand.getId());
    }

    public BigDecimal getFinalPriceToPay(OrderBasicInfoVO orderBasicInfo, Boolean balanceFirst) {
        BigDecimal price = new BigDecimal(orderBasicInfo.getPrice());
        BigDecimal serviceFee = new BigDecimal(orderBasicInfo.getServiceFee());
        BigDecimal discountAmount = new BigDecimal(orderBasicInfo.getDiscountAmount());
        BigDecimal finalPrice = price.add(serviceFee).subtract(discountAmount);

        if (balanceFirst) {
            // 获取账户余额
            WalletAccountVO walletBalance = walletAccountService.getBalance(AuthUserContext.get().getId());
            if (walletBalance == null) throw new TutorHeroesException("钱包账户异常！");

            if (walletBalance.getBalance().compareTo(finalPrice) > 0) {
                throw new TutorHeroesException("余额大于订单支付金额！");
            }
            finalPrice = finalPrice.subtract(walletBalance.getBalance());
            log.info("真实支付价格计算公式 {}(订单金额) + {}(服务费) - {}(优惠金额) - {}(钱包余额) = {}", price, serviceFee, discountAmount, walletBalance, finalPrice);
        } else {
            log.info("真实支付价格计算公式 {}(订单金额) + {}(服务费) - {}(优惠金额) = {}", price, serviceFee, discountAmount, finalPrice);
        }

        return finalPrice;
    }
}
