package com.seahigh.tutorheroes.demand.constant;

public enum DemandBudgetCurrencyEnum {
    /**
     * 需求预算 - 货币种类
     *    1. CNY 2. USD 3. GBP etc
     */
    CNY("人民币", 1),
    USD("美元", 2),
    GBP("英镑",3),
    ;

    public String currency;
    public Integer value;

    DemandBudgetCurrencyEnum(String currency, Integer value) {
        this.currency = currency;
        this.value = value;
    }
}
