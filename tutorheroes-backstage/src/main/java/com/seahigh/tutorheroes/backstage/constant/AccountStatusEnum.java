package com.seahigh.tutorheroes.backstage.constant;

/**
 * @author wangyonggang
 * @date 2023/5/25
 * @description
 */
public enum AccountStatusEnum {
    /**
     * 正常
     */
    NORMAL(1),

    /**
     * 禁用
     */
    DISABLE(0);

    private final Integer value;

    AccountStatusEnum(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}
