package com.seahigh.tutorheroes.service.constant;

/**
 * @author wangyonggang
 * @date 2023/4/19
 * @description
 */
public class ServiceGoodsStatusConstant {
    public static final Integer NOT_ON_SALE = 0;

    public static final Integer AUDITING = 1;

    public static final Integer ON_SALE = 2;

    public static final Integer REJECTED = 3;

    public static final Integer VIOLATION = 4;

    public static final Integer PAUSED = 5;

    public static String getNameByValue(Integer value) {
        if (NOT_ON_SALE.equals(value)) {
            return "未上架";
        } else if (AUDITING.equals(value)) {
            return "等待审核";
        } else if (ON_SALE.equals(value)) {
            return "已上架";
        } else if (REJECTED.equals(value)) {
            return "审核驳回";
        } else if (VIOLATION.equals(value)) {
            return "违规下架";
        } else if (PAUSED.equals(value)) {
            return "暂停上架";
        } else {
            throw new IllegalArgumentException("Invalid service goods status value");
        }
    }

    public static Integer getValueByName(String name) {
        if ("未上架".equals(name)) {
            return NOT_ON_SALE;
        } else if ("等待审核".equals(name)) {
            return AUDITING;
        } else if ("已上架".equals(name)) {
            return ON_SALE;
        } else if ("审核驳回".equals(name)) {
            return REJECTED;
        } else if ("违规下架".equals(name)) {
            return VIOLATION;
        } else if ("暂停上架".equals(name)) {
            return PAUSED;
        } else {
            throw new IllegalArgumentException("Invalid service goods status name");
        }
    }
}
