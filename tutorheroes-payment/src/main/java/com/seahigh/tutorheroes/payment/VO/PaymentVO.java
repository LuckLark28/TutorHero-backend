package com.seahigh.tutorheroes.payment.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/6/28
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PaymentVO extends BaseVO {
    /**
     * 用户的id
     */
    private Long userId;

    /**
     * 本次支付关联的订单号
     */
    private Long orderId;

    /**
     * 支付用途的类别
     * @see com.seahigh.tutorheroes.remote.payment.constant.PaymentTypeEnum
     */
    private String paymentType;

    /**
     * 支付方式的类别
     * @see com.seahigh.tutorheroes.remote.payment.constant.PaymentMethodEnum
     */
    private String paymentMethod;

    /**
     * 根据支付类别的不同, 去不同的表查对应支付详情
     */
    private Long paymentId;

    /**
     * 订单金额
     */
    private String totalAmount;

    /**
     * 实收金额
     */
    private String receiptAmount;

    /**
     * 开票金额
     */
    private String invoiceAmount;
}
