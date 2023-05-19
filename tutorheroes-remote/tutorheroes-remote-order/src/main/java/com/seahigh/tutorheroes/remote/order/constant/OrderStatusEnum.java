package com.seahigh.tutorheroes.remote.order.constant;

import com.seahigh.tutorheroes.common.exception.TutorHeroesException;

/**
 * @author wangyonggang
 * @date 2023/5/17
 * @description
 */
public enum OrderStatusEnum {
    /**
     * 订单状态，订单支付成功后:
     * 0. 待支付，
     * 1. 已支付，
     * 2. 订单交付
     * 3，订单 revision
     * 4，订单关闭
     * 5，订单发起退款
     * 6，订单退款成功
     * 7. 订单超时失败
     */
    PENDING_PAYMENT(0, "待支付"),
    PAID(1, "已支付"),
    DELIVERED(2, "订单交付"),
    REVISION(3, "订单 revision"),
    CLOSED(4, "订单关闭"),
    REFUND(5, "订单发起退款"),
    REFUNDED(6, "订单退款成功"),
    TIMEOUT(7, "订单超时失败")
    ;

    private final Integer value;
    private final String name;

    OrderStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public static Integer getValueByName() {
        return null;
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

    public Integer getValue() {
        return value;
    }

    public String getName() {
        return name;
    }
}
