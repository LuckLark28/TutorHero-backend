package com.seahigh.tutorheroes.common.cache.constant;

/**
 * @author wangyonggang
 * @date 2023/6/29
 * @description
 */
public enum PaymentCacheNames {
    TOP_UP("top_up"),
    ;

    private final String name;

    PaymentCacheNames(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
