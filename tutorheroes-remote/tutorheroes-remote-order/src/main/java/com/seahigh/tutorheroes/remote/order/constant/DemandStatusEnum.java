package com.seahigh.tutorheroes.remote.order.constant;

public enum DemandStatusEnum {
    WAIT_BIDDING("TutorHero 竞价中", 0),
    BID_ACCEPTED("已成交", 1),
    TIME_OUT("已超时失效",2),
    WAIT_PAY("等待支付", 3),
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
