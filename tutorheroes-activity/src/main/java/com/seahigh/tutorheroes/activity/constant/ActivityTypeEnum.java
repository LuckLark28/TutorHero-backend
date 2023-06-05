package com.seahigh.tutorheroes.activity.constant;

/**
 * @author wangyonggang
 * @date 2023/6/4
 * @description
 */
public enum ActivityTypeEnum {
    CREATED(1, "订单创建"),
    PAID(2, "订单支付"),
    DELIVERY(3, "交付记录"),
    VIDEO_CALL(4, "视频会议"),
    REFUND(5, "退款"),
    REVISION(6, "修改订单"),
    ;

    private final Integer value;
    private final String name;

    ActivityTypeEnum(Integer value, String name) {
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
