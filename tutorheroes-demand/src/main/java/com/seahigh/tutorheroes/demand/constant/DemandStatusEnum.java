package com.seahigh.tutorheroes.demand.constant;

public enum DemandStatusEnum {
    /**
     * 需求状态, 0: 等待招标, 1: 成功招标, 2: 超时
     */
    WAIT_BIDDING("等待招标", 0),
    BIDDING_SUCCESS("成功招标", 1),
    TIME_OUT("超时",2),
    ;

    public String name;
    public Integer value;

    DemandStatusEnum(String name, Integer value) {
        this.name = name;
        this.value = value;
    }
}
