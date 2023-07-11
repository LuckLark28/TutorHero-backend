package com.seahigh.tutorheroes.service.constant;

import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/4/19
 * @description
 */
public class PricePackageConstant {

    public static final Integer BASIC = 0;

    public static final Integer STANDARD = 1;

    public static final Integer PREMIUM = 2;

    public static final BigDecimal APPLICATION_DEFAULT_PRICE = new BigDecimal(1500);

    public static final BigDecimal TUTORIAL_DEFAULT_PRICE = new BigDecimal(2500);

    public static final BigDecimal HOMEWORK_DEFAULT_PRICE = new BigDecimal(2000);

    public static final int DEFAULT_DELIVERY_TIME = 5;

    public static String getNameByValue(Integer value) {
        if (BASIC.equals(value)) {
            return "basic";
        } else if (STANDARD.equals(value)) {
            return "standard";
        } else if (PREMIUM.equals(value)) {
            return "premium";
        } else {
            throw new IllegalArgumentException("Invalid price package type value");
        }
    }

    public static Integer getValueByName(String name) {
        if ("basic".equals(name)) {
            return BASIC;
        } else if ("standard".equals(name)) {
            return STANDARD;
        } else if ("premium".equals(name)) {
            return PREMIUM;
        } else {
            throw new IllegalArgumentException("Invalid price package type name");
        }
    }
}
