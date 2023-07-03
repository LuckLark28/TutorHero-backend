package com.seahigh.tutorheroes.business.constant;

/**
 * @author wangyonggang
 * @date 2023/7/3
 * @description
 */
public enum MessageReadStatusEnum {
    READ(1),
    UNREAD(0),
    ;

    private final Integer value;

    MessageReadStatusEnum(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}
