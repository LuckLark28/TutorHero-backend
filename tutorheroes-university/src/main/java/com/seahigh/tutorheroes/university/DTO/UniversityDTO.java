package com.seahigh.tutorheroes.university.DTO;

import javax.validation.constraints.NotNull;

public class UniversityDTO {
    /**
     * 中文 学校名称
     */
    @NotNull(message = "学校名称不能为空")
    private String chineseName;

    /**
     * 英文 学校名称
     */
    @NotNull(message = "学校英文名称不能为空")
    private String englishName;

    @NotNull(message = "学校缩写不能为空")
    private String abbreviation;

    /**
     * 学校官网
     */
    @NotNull(message = "学校官网不能为空")
    private String website;

    /**
     * 学校地址
     */
    @NotNull(message = "学校地址不能为空")
    private String address;

    /**
     * 学校logo
     */
    @NotNull(message = "学校logo不能为空")
    private String logo;

    /**
     * 学校简介
     */
    private String introduction;

    /**
     * 学校等级
     */
    private Integer level;

    /**
     * 学校所在城市
     */
    private String city;

    /**
     * 学校所在省份
     */
    private String province;

    /**
     * 学校所在国家
     */
    @NotNull(message = "学校所在国家不能为空")
    private String country;

    /**
     * 学校邮箱域名
     */
    @NotNull(message = "学校邮箱域名不能为空")
    private String emailDomain;
}
