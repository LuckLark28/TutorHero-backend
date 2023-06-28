package com.seahigh.tutorheroes.payment.constant.coupon;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
public enum UserCouponStatusEnum {
    NORMAL("可使用"),
    EXPIRED("已过期"),
    USED("已使用"),
    ;

    private final String name;

    UserCouponStatusEnum(String name) {
        this.name = name;
    }

    public static UserCouponStatusEnum getByName(String status) {
        for (UserCouponStatusEnum statusEnum : UserCouponStatusEnum.values()) {
            if (statusEnum.getName().equals(status)) {
                return statusEnum;
            }
        }
        throw new IllegalArgumentException("No element matches " + status);
    }

    public String getName() {
        return name;
    }
}
