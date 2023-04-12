package com.seahigh.tutorheroes.remote.university.VO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
@Data
public class UniversityBasicInfoVO {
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
     * 缩写
     */
    private String abbreviation;
}
