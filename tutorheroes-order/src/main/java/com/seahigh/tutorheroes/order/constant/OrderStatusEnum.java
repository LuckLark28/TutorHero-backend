package com.seahigh.tutorheroes.order.constant;

/**
 * @author wangyonggang
 * @date 2023/6/2
 * @description
 */
public enum OrderStatusEnum {
    WAIT_PAY(0, "待支付"),
    PAID(1, "进行中"),
    DELIVERED(2, "交付待确认"),
    REVISION(3, "订单 revision"),
    FINISHED(4, "已完成"),
    REFUND_START(5, "订单发起退款"),
    REFUND_SUCCESS(6, "订单退款成功"),
    TIME_OUT(7, "超时失效")
    ;

    private final Integer value;

    private final String name;

    OrderStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public Integer getValue() {
        return value;
    }

    public String getName() {
        return name;
    }

    public static OrderStatusEnum getByValue(Integer value) {
        for (OrderStatusEnum statusEnum : OrderStatusEnum.values()) {
            if (statusEnum.getValue().equals(value)) {
                return statusEnum;
            }
        }
        throw new IllegalArgumentException("订单状态不存在");
    }

    public static Integer getValueByName(String name) {
        for (OrderStatusEnum statusEnum : OrderStatusEnum.values()) {
            if (statusEnum.getName().equals(name)) {
                return statusEnum.getValue();
            }
        }
        throw new IllegalArgumentException("订单状态不存在");
    }
}
