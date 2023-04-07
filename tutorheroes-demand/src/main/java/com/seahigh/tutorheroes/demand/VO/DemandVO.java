package com.seahigh.tutorheroes.demand.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DemandVO extends BaseVO {

    /**
     * 需求的发布者
     */
    private Long userId;

    /**
     * 需求的类别, 0: 课程辅导, 1: 作业辅导，2: 文书代写，3: 考前复习，4: 修改简历
     */
    private String category;

    /**
     * 需求需要的能力，即专业方向
     */
    private String[] abilities;

    /**
     * 学校 id
     */
    private Long universityId;

    /**
     * 课程编号
     */
    private String courseCode;


    /**
     * 需求标题
     */
    private String title;

    /**
     * 需求描述
     */
    private String detail;

    /**
     * 相关附件的URL，最多5个
     */
    private String[] attachments;

    /**
     * 需求预算
     */
    private Double budget;

    /**
     * 交付时间戳
     */
    private Long timeToDeliver;

    /**
     * 需求状态, 0: 等待招标, 1: 成功招标, 2: 超时
     */
    private Integer status;
}
