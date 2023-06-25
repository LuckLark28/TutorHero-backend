package com.seahigh.tutorheroes.payment.util;

import com.alipay.api.domain.Invoice;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.payment.access.PaymentAccess;
import com.seahigh.tutorheroes.payment.constant.PaymentTypeEnum;
import com.seahigh.tutorheroes.payment.model.Payment;
import com.seahigh.tutorheroes.payment.task.TaskEnum;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.business.feign.EmailFeignClient;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import com.seahigh.tutorheroes.remote.wallet.feign.CouponFeignClient;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/6/25
 * @description
 */
@Component
public class NewPaymentUtil {
    @Resource
    private PaymentAccess paymentAccess;
    @Resource
    private OrderFeignClient orderFeignClient;
    @Resource
    private CouponFeignClient couponFeignClient;
    @Resource
    private EmailFeignClient emailFeignClient;

    public void newPayment(OrderBasicInfoVO orderBasicInfo, PaymentTypeEnum paymentTypeEnum, Long correspondingPaymentId, BigDecimal totalAmount, BigDecimal receiptAmount, BigDecimal invoiceAmount) {
        Long orderId = Long.valueOf(orderBasicInfo.getId());
        // 2， 插入 Payment 表
        Payment payment = new Payment();
        payment.setUserId(orderBasicInfo.getCustomerId());
        payment.setOrderId(orderId);
        payment.setPaymentType(paymentTypeEnum.getValue());
        payment.setPaymentId(correspondingPaymentId);
        payment.setTotalAmount(totalAmount);
        payment.setReceiptAmount(receiptAmount);
        payment.setInvoiceAmount(invoiceAmount);
        paymentAccess.createNewPayment(payment);

        // 3. 修改订单状态
        orderFeignClient.orderPaid(orderId);

        // 4. 如果使用了券，把券消费掉
        if (new BigDecimal(orderBasicInfo.getDiscountAmount()).compareTo(new BigDecimal("0")) != 0) {
            couponFeignClient.useCoupon(orderId);
        }

        // 5.发送通知给 tutor
        EmailDTO emailDTO = new EmailDTO();
        emailDTO.setContent(String.format("%s-%s-%s-%s", orderBasicInfo.getCustomerId(), orderBasicInfo.getTutorId(), orderId, receiptAmount));
        emailFeignClient.sendOrderPaidEmail(emailDTO);
    }
}
