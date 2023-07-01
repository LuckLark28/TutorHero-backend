package com.seahigh.tutorheroes.activity.task;

/**
 * @author wangyonggang
 * @date 2023/7/1
 * @description
 */
public enum TaskEnum {
    DELIVERY_CONFIRM("auto:delivery:confirm"),
    ;

    private final String key;

    TaskEnum(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }
}
