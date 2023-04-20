package com.seahigh.tutorheroes.service.DTO;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/4/17
 * @description
 */
@Data
public class ServicePricePackageDTO {
    private Long id;

    private String name;

    private String detail;

    private Integer deliveryTime;

    private BigDecimal price;

    /**
     * 课程辅导相关字段
     */
    private String lessonCount;

    private String includingPlayback;

    private String isFreeAnswer;

    private String isCustomize;

    private String isExplainQuestion;

    /**
     * 留学申请相关字段
     */
    private Integer personalStatementCount;

    private Integer resumeCount;

    private Integer recommendLetterCount;

    private Integer researchProposalCount;

    private Boolean includingDraft;

    private Integer revisionTimes;

    private String[] country;

    private String[] degree;

    /**
     * 作业辅导相关字段
     */

    private Integer homeworkCount;

    private Boolean includingOriginal;

    private Boolean includingTutorial;

}
