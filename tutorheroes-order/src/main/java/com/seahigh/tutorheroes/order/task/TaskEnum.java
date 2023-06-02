package com.seahigh.tutorheroes.order.task;

/**
 * @author wangyonggang
 * @date 2023/5/22
 * @description
 */
public enum TaskEnum {
    OFFER_TIMEOUT("offer:timeout"),
    ;

    private final String key;

    TaskEnum(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }
}
