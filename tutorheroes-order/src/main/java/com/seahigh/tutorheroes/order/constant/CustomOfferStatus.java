package com.seahigh.tutorheroes.order.constant;

/**
 * @author wangyonggang
 * @date 2023/5/7
 * @description
 */
public class CustomOfferStatus {
    public static final Integer VALID = 0;

    public static final Integer ACCEPTED = 1;

    public static final Integer TIMEOUT = 2;

    public static String getNameByValue(Integer value) {
        if (VALID.equals(value)) {
            return "有效";
        } else if (ACCEPTED.equals(value)) {
            return "被接受";
        } else if (TIMEOUT.equals(value)) {
            return "超时失效";
        } else {
            throw new IllegalArgumentException("Invalid custom offer status value");
        }
    }

    public static Integer getValueByName(String name) {
        if ("有效".equals(name)) {
            return VALID;
        } else if ("被接受".equals(name)) {
            return ACCEPTED;
        } else if ("超时失效".equals(name)) {
            return TIMEOUT;
        } else {
            throw new IllegalArgumentException("Invalid custom offer status name");
        }
    }
}
