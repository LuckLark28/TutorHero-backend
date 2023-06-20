package com.seahigh.tutorheroes.backstage.constant;

/**
 * @author wangyonggang
 * @date 2023/6/1
 * @description
 */
public enum BannerStatusEnum {
    /**
     * 正常
     */
    NORMAL(1, "上架"),

    /**
     * 禁用
     */
    DISABLE(0, "下架");

    private final Integer value;

    private final String name;

    BannerStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public Integer getValue() {
        return value;
    }

    public String getName() { return name; }

    public static String getNameByValue(Integer value) {
        for (BannerStatusEnum bannerStatusEnum : BannerStatusEnum.values()) {
            if (bannerStatusEnum.getValue().equals(value)) {
                return bannerStatusEnum.getName();
            }
        }
        throw new IllegalArgumentException("No element matches " + value);
    }

    public static BannerStatusEnum getEnumByName(String name) {
        for (BannerStatusEnum bannerStatusEnum : BannerStatusEnum.values()) {
            if (bannerStatusEnum.getName().equals(name)) {
                return bannerStatusEnum;
            }
        }
        throw new IllegalArgumentException("No element matches " + name);
    }
}
