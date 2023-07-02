package com.seahigh.tutorheroes.order.task;

/**
 * @author wangyonggang
 * @date 2023/5/22
 * @description
 */
public enum TaskEnum {
    DEMAND_TIMEOUT("demand:timeout"),

    OFFER_TIMEOUT("offer:timeout"),

    AUTO_RATE("rate:auto"),

    DELIVERY_CONFIRM("auto:delivery:confirm"),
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
