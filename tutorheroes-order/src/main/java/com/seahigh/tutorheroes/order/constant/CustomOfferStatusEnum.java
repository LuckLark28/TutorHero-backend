package com.seahigh.tutorheroes.order.constant;

/**
 * @author wangyonggang
 * @date 2023/5/7
 * @description
 */
public enum CustomOfferStatusEnum {

    VALID(0, "待接受"),
    ACCEPTED(1, "已接受"),
    TIMEOUT(2, "超时失效"),
    DECLINED(3, "竞价失败")
    ;

    private final Integer value;
    private final String name;

    CustomOfferStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public Integer getValue() {
        return value;
    }

    public String getName() {
        return name;
    }

    public static CustomOfferStatusEnum getByValue(Integer value) {
        for (CustomOfferStatusEnum statusEnum : CustomOfferStatusEnum.values()) {
            if (statusEnum.getValue().equals(value)) {
                return statusEnum;
            }
        }
        return null;
    }
}
