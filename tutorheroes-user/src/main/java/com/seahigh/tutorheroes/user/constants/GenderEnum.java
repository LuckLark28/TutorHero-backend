package com.seahigh.tutorheroes.user.constants;

import com.mysql.jdbc.log.Log;
import lombok.extern.slf4j.Slf4j;

/**
 * @author wangyonggang
 * @date 2023/6/11
 * @description
 */
@Slf4j
public enum GenderEnum {
    UNKNOWN(0, "保密"),
    MALE(1, "男生"),
    FEMALE(2, "女生"),
    ;
    private final int value;
    private final String name;

    GenderEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    public int getValue() {
        return value;
    }

    public String getName() {
        return name;
    }

    public static GenderEnum getByValue(int value) {
        for (GenderEnum genderEnum : GenderEnum.values()) {
            if (genderEnum.getValue() == value) {
                return genderEnum;
            }
        }
        throw new IllegalArgumentException("No element matches " + value);
    }

    public static GenderEnum getByName(String name) {
        for (GenderEnum genderEnum : GenderEnum.values()) {
            if (genderEnum.getName().equals(name)) {
                return genderEnum;
            }
        }
        throw new IllegalArgumentException("No element matches " + name);
    }
}
