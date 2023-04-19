package com.seahigh.tutorheroes.service.constant;

/**
 * @author wangyonggang
 * @date 2023/4/19
 * @description
 */
public class PricePackageTypeConstant {

    public static final Integer BASIC = 0;

    public static final Integer STANDARD = 1;

    public static final Integer PREMIUM = 1;

    public static String getNameByValue(Integer value) {
        if (BASIC.equals(value)) {
            return "基础套餐";
        } else if (STANDARD.equals(value)) {
            return "标准套餐";
        } else if (PREMIUM.equals(value)) {
            return "高级套餐";
        } else {
            throw new IllegalArgumentException("Invalid price package type value");
        }
    }

    public static Integer getValueByName(String name) {
        if ("基础套餐".equals(name)) {
            return BASIC;
        } else if ("标准套餐".equals(name)) {
            return STANDARD;
        } else if ("高级套餐".equals(name)) {
            return PREMIUM;
        } else {
            throw new IllegalArgumentException("Invalid price package type name");
        }
    }
}
