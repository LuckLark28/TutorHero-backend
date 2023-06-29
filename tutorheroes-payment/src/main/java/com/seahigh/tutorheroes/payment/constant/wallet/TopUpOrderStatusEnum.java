package com.seahigh.tutorheroes.payment.constant.wallet;

/**
 * @author wangyonggang
 * @date 2023/6/29
 * @description
 */
public enum TopUpOrderStatusEnum {
    WAIT_PAY(0, "待支付"),
    PAY_SUCCESS(1, "支付成功"),
    PAY_FAIL(2, "超时失效"),
    ;

    private final Integer value;

    private final String name;

    TopUpOrderStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public Integer getValue() {
        return value;
    }

    public String getName() {
        return name;
    }
}
