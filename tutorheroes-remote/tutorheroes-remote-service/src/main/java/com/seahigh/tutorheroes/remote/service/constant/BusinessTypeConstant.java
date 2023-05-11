package com.seahigh.tutorheroes.remote.service.constant;

/**
 * @author wangyonggang
 * @date 2023/4/19
 * @description
 */
public class BusinessTypeConstant {
    public static final Integer APPLICATION = 1;

    public static final Integer TUTORIAL = 2;

    public static final Integer HOMEWORK = 3;

    public static String getNameByValue(Integer value) {
        if (APPLICATION.equals(value)) {
            return "留学申请";
        } else if (TUTORIAL.equals(value)) {
            return "课程辅导";
        } else if (HOMEWORK.equals(value)) {
            return "作业辅导";
        } else {
            throw new IllegalArgumentException("Invalid business type value");
        }
    }

    public static Integer getValueByName(String name) {
        if ("留学申请".equals(name)) {
            return APPLICATION;
        } else if ("课程辅导".equals(name)) {
            return TUTORIAL;
        } else if ("作业辅导".equals(name)) {
            return HOMEWORK;
        } else {
            throw new IllegalArgumentException("Invalid business type name");
        }
    }
}
