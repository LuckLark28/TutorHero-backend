package com.seahigh.tutorheroes.university.constant;

import com.seahigh.tutorheroes.common.exception.TutorHeroesException;

/**
 * @author wangyonggang
 * @date 2023/7/21
 * @description
 */
public enum OrderCaseStatusEnum {

    WAIT_VERIFY(0, "待审核"),
    VERIFIED(1, "已审核"),
    REJECTED(2, "已下架"),
    ;

    private final Integer value;

    private final String name;

    OrderCaseStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public Integer getValue() {
        return value;
    }

    public String getName() {
        return name;
    }

    public static OrderCaseStatusEnum getByValue(Integer value) {
        for (OrderCaseStatusEnum orderCaseStatusEnum : OrderCaseStatusEnum.values()) {
            if (orderCaseStatusEnum.getValue().equals(value)) {
                return orderCaseStatusEnum;
            }
        }
        throw new TutorHeroesException("订单案例状态不存在");
    }

    public static OrderCaseStatusEnum getByName(String name) {
        for (OrderCaseStatusEnum orderCaseStatusEnum : OrderCaseStatusEnum.values()) {
            if (orderCaseStatusEnum.getName().equals(name)) {
                return orderCaseStatusEnum;
            }
        }
        throw new TutorHeroesException("订单案例状态不存在");
    }
}
