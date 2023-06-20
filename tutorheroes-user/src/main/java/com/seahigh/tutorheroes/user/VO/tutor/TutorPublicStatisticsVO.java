package com.seahigh.tutorheroes.user.VO.tutor;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@Data
public class TutorPublicStatisticsVO {
    private String id;

    /**
     * 综合评论数
     */
    private Integer rateCount;

    /**
     * 综合评分
     */
    private String averageRate;

    /**
     * 平均回复时长
     */
    private Integer averageResponseTime;

    /**
     * 按时交付率
     */
    private Integer deliverOnTimeRate;

    /**
     * tutor 等级
     */
    private String level;
}
