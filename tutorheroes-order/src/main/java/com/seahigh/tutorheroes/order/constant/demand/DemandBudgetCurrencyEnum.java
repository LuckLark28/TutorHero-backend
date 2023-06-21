package com.seahigh.tutorheroes.order.constant.demand;

public enum DemandBudgetCurrencyEnum {
    /**
     * 需求预算 - 货币种类
     *    0. CNY 1. USD 2. GBP etc
     */
    CNY("人民币", 0),
    USD("美元", 1),
    GBP("英镑",2)
    ;

    public final String currency;
    public final Integer value;

    public String getCurrency() {
        return currency;
    }

    public Integer getValue() {
        return value;
    }

    public static DemandBudgetCurrencyEnum getByValue(Integer value) {
        for (DemandBudgetCurrencyEnum e : DemandBudgetCurrencyEnum.values()) {
            if (e.getValue().equals(value)) {
                return e;
            }
        }
        return null;
    }

    DemandBudgetCurrencyEnum(String currency, Integer value) {
        this.currency = currency;
        this.value = value;
    }
}
