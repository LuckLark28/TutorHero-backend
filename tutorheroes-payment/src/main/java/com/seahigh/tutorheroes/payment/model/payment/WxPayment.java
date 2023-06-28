package com.seahigh.tutorheroes.payment.model.payment;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/6/8
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class WxPayment extends BaseModel {
    private Long orderId;

    /**
     * 支付宝的交易号，支付宝交易凭证
     */
    private String transactionId;

    /**
     * 银行类别
     */
    private String bankType;

    /**
     * 用户在服务商appid下的唯一标识
     */
    private String openId;

    /**
     * 订单金额。本次交易支付订单金额，单位为人民币（元），精确到小数点后 2 位
     */
    private BigDecimal total;

    /**
     * 付款金额。用户在交易中支付的金额
     */
    private BigDecimal payerTotal;

    /**
     * 交易支付时间。格式为 时间戳
     */
    private Long successTime;
}
