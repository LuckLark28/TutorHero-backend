package com.seahigh.tutorheroes.payment.constant;

/**
 * @author wangyonggang
 * @date 2023/5/19
 * @description
 */
public enum PaymentTypeEnum {
    ALIPAY(1, "支付宝"),
    WECHAT_PAY(2, "微信支付"),
    VISA_PAY(3, "VISA支付"),
    ;

    private final Integer value;
    private final String name;

    PaymentTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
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

}
