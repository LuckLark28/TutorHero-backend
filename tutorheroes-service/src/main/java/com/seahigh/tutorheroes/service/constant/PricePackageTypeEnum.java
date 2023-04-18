package com.seahigh.tutorheroes.service.constant;

import com.seahigh.tutorheroes.common.exception.TutorHeroesException;

/**
 * @author wangyonggang
 * @date 2023/4/18
 * @description
 */
public enum PricePackageTypeEnum {
    BASIC("basic", 0),

    STANDARD("standard", 1),

    PREMIUM("premium", 2),
    ;

    public String name;
    public Integer value;

    PricePackageTypeEnum(String name, Integer value) {
        this.name = name;
        this.value = value;
    }

    public static String getNameByValue(Integer value) {
        for (PricePackageTypeEnum pricePackageTypeEnum : PricePackageTypeEnum.values()) {
            if (pricePackageTypeEnum.value.equals(value)) {
                return pricePackageTypeEnum.name;
            }
        }
        throw new TutorHeroesException("Invalid price package type value");
    }

    public static Integer getValueByName(String name) {
        for (PricePackageTypeEnum pricePackageTypeEnum : PricePackageTypeEnum.values()) {
            if (pricePackageTypeEnum.name.equals(name)) {
                return pricePackageTypeEnum.value;
            }
        }
        throw new TutorHeroesException("非法的价格包类型");
    }
}
