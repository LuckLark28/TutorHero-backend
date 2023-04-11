package com.seahigh.tutorheroes.user.constants;

import java.util.HashMap;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
public enum TutorDegreeEnum {
    PHD("博士", 1),

    MASTER("硕士", 2),

    BACHELOR("本科", 3)
    ;

    public static String getNameByValue(Integer value) {
        for (TutorDegreeEnum tutorDegreeEnum : TutorDegreeEnum.values()) {
            if (tutorDegreeEnum.getValue().equals(value)) {
                return tutorDegreeEnum.getName();
            }
        }
        return null;
    }

    private String name;
    private Integer value;

    TutorDegreeEnum(String name, Integer value) {
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }
}
