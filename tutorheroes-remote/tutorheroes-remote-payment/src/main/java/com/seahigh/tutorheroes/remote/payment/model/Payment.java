package com.seahigh.tutorheroes.remote.payment.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Data
public class Payment extends BaseModel {
    public static final String DISTRIBUTED_ID_KEY = "tutorheroes-payment";

    /**
     * 用户的id
     */
    @NotNull(message = "用户 id 不能为空")
    private Long userId;

    /**
     * 本次支付关联的订单号
     */
    private Long orderId;

    /**
     * @see com.seahigh.tutorheroes.remote.payment.constant.PaymentMethodEnum
     */
    private Integer paymentMethod;

    /**
     * 支付方式的类别
     * @see com.seahigh.tutorheroes.remote.payment.constant.PaymentTypeEnum
     */
    private Integer paymentType;

    /**
     * 根据支付类别的不同, 去不同的表查对应支付详情
     */
    private Long paymentId;

    /**
     * 订单金额
     */
    @NotNull(message = "订单金额不能为空")
    private BigDecimal totalAmount;

    /**
     * 实收金额
     * 在订单结束，给 tutor 结款时，会有冷静期，冷静期结束以后，才会设置这个值
     * 在提款时，目前的提款是手动的，需要后台人员去人工转账，当转账以后会设置这个值
     */
    private BigDecimal receiptAmount;

    /**
     * 开票金额
     */
    private BigDecimal invoiceAmount;
}
