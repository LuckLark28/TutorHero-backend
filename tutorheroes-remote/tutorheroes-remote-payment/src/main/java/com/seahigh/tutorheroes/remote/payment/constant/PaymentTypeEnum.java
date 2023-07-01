package com.seahigh.tutorheroes.remote.payment.constant;

/**
 * @author wangyonggang
 * @date 2023/5/19
 * @description
 */
public enum PaymentTypeEnum {
    ALIPAY(1, "支付宝"),
    WECHAT_PAY(2, "微信支付"),
    VISA_PAY(3, "VISA支付"),
    WALLET_PAY(4, "钱包余额支付"),
    REFUND_TO_WALLET(5, "订单退款"),
    BILL_TO_WALLET(6, "订单收款"),
    WITHDRAW(7, "钱包提现"),
    TOP_UP(8, "钱包充值"),
    NEW_DEMAND(9, "发布需求")
    ;

    private final Integer value;
    private final String name;

    PaymentTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public static PaymentTypeEnum getByValue(Integer paymentType) {
        for (PaymentTypeEnum paymentTypeEnum : PaymentTypeEnum.values()) {
            if (paymentTypeEnum.getValue().equals(paymentType)) {
                return paymentTypeEnum;
            }
        }
        throw new IllegalArgumentException("No element matches " + paymentType);
    }

    public Integer getValue() {
        return value;
    }

    public String getName() {
        return name;
    }

    public static PaymentTypeEnum getPaymentType(Integer value) {
        for (PaymentTypeEnum paymentTypeEnum : PaymentTypeEnum.values()) {
            if (paymentTypeEnum.getValue().equals(value)) {
                return paymentTypeEnum;
            }
        }
        return null;
    }

    public static Boolean isIncome(Integer value) {
        switch (value) {
            case 1:
            case 2:
            case 3:
            case 4:
            case 7:
            case 9:
                return false;
            default:
                return true;
        }
    }

}
