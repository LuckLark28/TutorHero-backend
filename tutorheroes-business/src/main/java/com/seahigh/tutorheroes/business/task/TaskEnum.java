package com.seahigh.tutorheroes.business.task;

/**
 * @author wangyonggang
 * @date 2023/6/9
 * @description
 */
public enum TaskEnum {
    CHAT_NOTIFICATION("chat:notification"),
    ;

    private final String key;

    TaskEnum(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }
}
