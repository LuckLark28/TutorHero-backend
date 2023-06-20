package com.seahigh.tutorheroes.university.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class University extends BaseModel {

    /**
     * 中文 学校名称
     */
    private String chineseName;

    /**
     * 英文 学校名称
     */
    private String englishName;

    /**
     * 学校缩写
     */
    private String abbreviation;

    /**
     * 学校官网
     */
    private String website;

    /**
     * 学校地址
     */
    private String address;

    /**
     * 学校logo
     */
    private String logo;

    /**
     * 学校简介
     */
    private String introduction;

    /**
     * QS 排名
     */
    private Integer qsRank;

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
    private String country;

    /**
     * 学校邮箱域名
     */
    private String emailDomain;

}
