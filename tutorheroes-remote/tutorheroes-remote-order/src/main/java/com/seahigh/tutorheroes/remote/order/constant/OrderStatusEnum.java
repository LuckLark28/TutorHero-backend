package com.seahigh.tutorheroes.remote.order.constant;

import com.seahigh.tutorheroes.common.exception.TutorHeroesException;

/**
 * @author wangyonggang
 * @date 2023/5/17
 * @description
 */
public enum OrderStatusEnum {
    PENDING_PAYMENT(0, "待支付"),
    IN_PROGRESS(1, "进行中"),
    DELIVERED(2, "交付待确认"),
    REVISION(3, "订单 revision"),
    WAIT_RATE(4, "待评价"),
    PENDING_REFUND(5, "订单发起退款"),
    REFUNDED(6, "订单退款成功"),
    TIMEOUT(7, "订单超时失败"),
    FINISHED(8, "已完成"),
    ;

    private final Integer value;
    private final String name;

    OrderStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public static String getNameByValue(Integer value) {
        for (OrderStatusEnum orderStatusEnum : OrderStatusEnum.values()) {
            if (orderStatusEnum.value.equals(value)) {
                return orderStatusEnum.name;
            }
        }
        throw new TutorHeroesException("OrderStatus not found");
    }

    public static Integer getValueByName(String name) {
        for (OrderStatusEnum orderStatusEnum : OrderStatusEnum.values()) {
            if (orderStatusEnum.name.equals(name)) {
                return orderStatusEnum.value;
            }
        }
        throw new TutorHeroesException("OrderStatus not found");
    }

    public static OrderStatusEnum getByValue(Integer status) {
        for (OrderStatusEnum orderStatusEnum : OrderStatusEnum.values()) {
            if (orderStatusEnum.value.equals(status)) {
                return orderStatusEnum;
            }
        }
        throw new TutorHeroesException("OrderStatus not found");
    }

    public Integer getValue() {
        return value;
    }

    public String getName() {
        return name;
    }
}
