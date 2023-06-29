package com.seahigh.tutorheroes.payment.model.payment;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/5/19
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AlipayPayment extends BaseModel {
    private String outTradeNo;

    /**
     * 支付宝的交易号，支付宝交易凭证
     */
    private String tradeNo;

    /**
     * 买家支付宝账号ID, 以 2088 开头的纯 16 位数字
     */
    private String buyerId;

    /**
     * 卖家支付宝账号ID, 以 2088 开头的纯 16 位数字
     */
    private String sellerId;

    /**
     * 订单金额。本次交易支付订单金额，单位为人民币（元），精确到小数点后 2 位
     */
    private BigDecimal totalAmount;

    /**
     * 实收金额。商家在交易中实际收到的款项，单位为元，精确到小数点后 2 位
     */
    private BigDecimal receiptAmount;

    /**
     * 开票金额。用户在交易中支付的可开发票的金额
     */
    private BigDecimal invoiceAmount;

    /**
     * 付款金额。用户在交易中支付的金额
     */
    private BigDecimal buyerPayAmount;

    /**
     * 交易支付时间。格式为 时间戳
     */
    private Long gmtPayment;

    /**
     * 交易支付使用的资金渠道。详见资金明细信息说明
     * <a href="https://opendocs.alipay.com/open/270/105902?pathHash=d5cd617e">...</a>
     */
    private String fundBillList;
}
