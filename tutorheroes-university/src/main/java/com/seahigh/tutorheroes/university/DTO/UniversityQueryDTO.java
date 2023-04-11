package com.seahigh.tutorheroes.university.DTO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@Data
public class UniversityQueryDTO {
    private Long id;

    /**
     * 中文 学校名称
     */
    private String chineseName;

    /**
     * 英文 学校名称
     */
    private String englishName;

    /**
     * 学校等级
     */
    private Integer level;

    /**
     * 学校所在国家
     */
    private String country;

    /**
     * 学校邮箱域名
     */
    private String emailDomain;
}
