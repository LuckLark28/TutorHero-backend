package com.seahigh.tutorheroes.common.constants;

/**
 * @author wangyonggang
 * @date 2023/7/27
 * @description
 */
public enum BusinessTypeEnum {
    APPLICATION(1, "申请文书"),
    TUTORIAL(2, "课程辅导"),
    HOMEWORK(3, "作业辅导"),
    ;

    private final Integer value;
    private final String name;

    BusinessTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public Integer getValue() {
        return value;
    }

    public String getName() {
        return name;
    }

    public static BusinessTypeEnum getByValue(Integer value) {
        for (BusinessTypeEnum businessTypeEnum : BusinessTypeEnum.values()) {
            if (businessTypeEnum.getValue().equals(value)) {
                return businessTypeEnum;
            }
        }
        throw new IllegalArgumentException("Invalid business type value");
    }

    public static BusinessTypeEnum getByName(String name) {
        for (BusinessTypeEnum businessTypeEnum : BusinessTypeEnum.values()) {
            if (businessTypeEnum.getName().equals(name)) {
                return businessTypeEnum;
            }
        }
        throw new IllegalArgumentException("Invalid business type name");
    }
}
