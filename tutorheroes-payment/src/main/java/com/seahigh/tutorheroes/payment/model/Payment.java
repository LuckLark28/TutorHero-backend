package com.seahigh.tutorheroes.payment.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
public class Payment extends BaseModel {
    public static final String DISTRIBUTED_ID_KEY = "tutorheroes-payment";

    /**
     * 用户的id
     */
    private Long userId;

    /**
     * 本次支付关联的订单号
     */
    private Long orderId;

    /**
     * 支付方式的类别, 0 -> 支付宝, 1 -> 微信
     */
    private Integer paymentType;

    /**
     * 根据支付类别的不同, 去不同的表查对应支付详情
     */
    private Long paymentId;

    /**
     * 订单金额
     */
    private BigDecimal totalAmount;

    /**
     * 实收金额
     */
    private BigDecimal receiptAmount;

    /**
     * 开票金额
     */
    private BigDecimal invoiceAmount;
}
