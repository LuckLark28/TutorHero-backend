package com.seahigh.tutorheroes.order.constant.demand;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
public enum BidStatusEnum {
    WAIT_ACCEPT(0, "待接受"),
    ACCEPTED(1, "已接受"),
    FAILED(2, "竞标失败")
    ;

    private Integer value;
    private String name;

    BidStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public static BidStatusEnum getEnumByValue(Integer value) {
        for (BidStatusEnum bidStatusEnum : BidStatusEnum.values()) {
            if (bidStatusEnum.value.equals(value)) {
                return bidStatusEnum;
            }
        }
        throw new IllegalArgumentException("No matching constant for [" + value + "]");
    }

    public static BidStatusEnum getEnumByName(String name) {
        for (BidStatusEnum bidStatusEnum : BidStatusEnum.values()) {
            if (bidStatusEnum.name.equals(name)) {
                return bidStatusEnum;
            }
        }
        throw new IllegalArgumentException("No matching constant for [" + name + "]");
    }

    public Integer getValue() {
        return value;
    }

    public String getName() {
        return name;
    }
}
