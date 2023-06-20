package com.seahigh.tutorheroes.order.task;

/**
 * @author wangyonggang
 * @date 2023/5/22
 * @description
 */
public enum TaskEnum {
    OFFER_TIMEOUT("offer:timeout"),

    AUTO_RATE("rate:auto"),
    ;

    private final String key;

    TaskEnum(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public static void main(String[] args) {
        System.out.println(System.currentTimeMillis() / 1000);
    }
}
