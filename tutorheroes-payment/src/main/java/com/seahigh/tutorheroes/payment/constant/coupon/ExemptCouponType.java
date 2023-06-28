package com.seahigh.tutorheroes.payment.constant.coupon;

import java.util.Objects;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
public enum ExemptCouponType {
    SERVICE_FEE(0, "服务费减免券"),
    ;

    private final Integer value;
    private final String name;

    ExemptCouponType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public Integer getValue() {
        return value;
    }

    public String getName() {
        return name;
    }

    public static ExemptCouponType getByName(String name) {
        for (ExemptCouponType exemptCouponType : ExemptCouponType.values()) {
            if (Objects.equals(exemptCouponType.getName(), name)) {
                return exemptCouponType;
            }
        }
        throw new IllegalArgumentException("No matching constant for [" + name + "]");
    }

    public static ExemptCouponType getByValue(Integer value) {
        for (ExemptCouponType exemptCouponType : ExemptCouponType.values()) {
            if (Objects.equals(exemptCouponType.getValue(), value)) {
                return exemptCouponType;
            }
        }
        throw new IllegalArgumentException("No matching constant for [" + value + "]");
    }
}
