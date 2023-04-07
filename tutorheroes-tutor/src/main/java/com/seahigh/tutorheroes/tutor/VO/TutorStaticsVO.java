package com.seahigh.tutorheroes.tutor.VO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description 这个表的数据来自 redis
 */
@Data
public class TutorStaticsVO {
    private String tutorUuid;

    /**
     * 综合评论数
     */
    private Long rateCount;

    /**
     * 综合评分
     */
    private Float averageRate;

    /**
     * 平均回复时长
     */
    private Integer averageResponseTime;

    /**
     * 上次在线的时间
     */
    private Long lastOnlineTime;

    /**
     * 按时交付率
     */
    private Integer deliverOnTimeRate;

    /**
     * 订单完成率
     */
    private Integer orderCompletedRate;
}
