package com.seahigh.tutorheroes.remote.payment.constant;

/**
 * @author wangyonggang
 * @date 2023/7/2
 * @description
 */
public enum PaymentMethodEnum {
    ALIPAY(1, "支付宝"),
    WECHAT_PAY(2, "微信支付"),
    VISA_PAY(3, "VISA支付"),
    WALLET_PAY(4, "钱包余额支付"),
    ;

    private final Integer value;
    private final String name;

    PaymentMethodEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public static PaymentMethodEnum getByValue(Integer paymentMethod) {
        for (PaymentMethodEnum paymentMethodEnum : PaymentMethodEnum.values()) {
            if (paymentMethodEnum.getValue().equals(paymentMethod)) {
                return paymentMethodEnum;
            }
        }
        throw new IllegalArgumentException("No element matches " + paymentMethod);
    }

    public Integer getValue() {
        return value;
    }

    public String getName() {
        return name;
    }

    public static PaymentMethodEnum getPaymentType(Integer value) {
        for (PaymentMethodEnum paymentTypeEnum : PaymentMethodEnum.values()) {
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
