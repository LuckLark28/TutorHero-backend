package com.seahigh.tutorheroes.order.constant;

/**
 * @author wangyonggang
 * @date 2023/6/6
 * @description
 */
public enum RateTypeEnum {
    AUTO(0),
    FIRST(1),
    SECOND(2)
    ;

    private final Integer value;

    RateTypeEnum(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}
