package com.seahigh.tutorheroes.service.constant;

import com.seahigh.tutorheroes.common.exception.TutorHeroesException;

/**
 * @author wangyonggang
 * @date 2023/4/18
 * @description
 */
public enum BusinessTypeEnum {

    APPLICATION("留学申请", 1),
    TUTORIAL("课程辅导", 2),
    HOMEWORK("作业辅导", 3)
    ;

    public String name;
    public Integer value;

    BusinessTypeEnum(String name, Integer value) {
        this.name = name;
        this.value = value;
    }

    public static BusinessTypeEnum getNameByValue(Integer value) {
        for (BusinessTypeEnum businessTypeEnum : BusinessTypeEnum.values()) {
            if (businessTypeEnum.value.equals(value)) {
                return businessTypeEnum;
            }
        }
        throw new TutorHeroesException("Invalid business type value");
    }

    public static BusinessTypeEnum getValueByName(String name) {
        for (BusinessTypeEnum businessTypeEnum : BusinessTypeEnum.values()) {
            if (businessTypeEnum.name.equals(name)) {
                return businessTypeEnum;
            }
        }
        throw new TutorHeroesException("非法的业务类型");
    }
}
