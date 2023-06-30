package com.seahigh.tutorheroes.payment.task;

/**
 * @author wangyonggang
 * @date 2023/5/19
 * @description
 */
public enum TaskEnum {
    ALIPAY_CHECK("alipay-check"),
    WXPAY_CHECK("wxpay-check"),
    TOP_UP_CHECK("top-up-check"),
    AFTER_COOLING("after-cooling"),
    ;

    private final String key;

    TaskEnum(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }
}
