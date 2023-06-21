package com.seahigh.tutorheroes.order.constant.demand;

public enum DemandStatusEnum {
    /**
     * 需求状态, 0: 等待招标, 1: 成功招标, 2: 超时
     */
    WAIT_BIDDING("等待招标", 0),
    BID_ACCEPTED("成功招标", 1),
    TIME_OUT("超时",2)
    ;

    public final String name;
    public final Integer value;

    public String getName() {
        return name;
    }

    public Integer getValue() {
        return value;
    }

    public static DemandStatusEnum getByValue(Integer value) {
        for (DemandStatusEnum e : DemandStatusEnum.values()) {
            if (e.getValue().equals(value)) {
                return e;
            }
        }
        throw new IllegalArgumentException("No element matches " + value);
    }

    public static DemandStatusEnum getByName(String name) {
        for (DemandStatusEnum e : DemandStatusEnum.values()) {
            if (e.getName().equals(name)) {
                return e;
            }
        }
        throw new IllegalArgumentException("No element matches " + name);
    }

    DemandStatusEnum(String name, Integer value) {
        this.name = name;
        this.value = value;
    }
}
