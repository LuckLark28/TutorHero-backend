package com.seahigh.tutorheroes.wallet.constant;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
public enum CouponTypeEnum {
    DISCOUNT(0, "折扣券"),
    EXEMPT(1, "减免券"),
    TUTOR_BONUS(2, "tutor 返现券"),
    ;

    private final Integer value;
    private final String name;

    CouponTypeEnum(Integer value, String name) {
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
