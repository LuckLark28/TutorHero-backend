package com.seahigh.tutorheroes.wallet.constant;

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
}
