package com.seahigh.tutorheroes.user.constants;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
public enum TutorLevelEnum {

    BRONZE("铜牌tutor", 0),
    SILVER("银牌tutor", 1),
    GOLD("金牌tutor", 2);

    private static final String[] LEVELS = {"铜牌tutor", "银牌tutor", "金牌tutor"};

    public static String getLevelByValue(Integer value) {
        return LEVELS[value];
    }

    private String level;
    private Integer value;

    TutorLevelEnum(String level, Integer value) {
        this.level = level;
        this.value = value;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }
}
