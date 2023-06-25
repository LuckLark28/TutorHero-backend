package com.seahigh.tutorheroes.order.VO.demand;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DemandBasicVO extends BaseVO {
    /**
     * 需求的发布者
     */
    private Long userId;

    /**
     * 需求的类别
     * @see com.seahigh.tutorheroes.remote.service.constant.BusinessTypeConstant
     */
    private String businessType;

    /**
     * 需求需要的能力，即专业方向
     */
    private CourseCategoryVO ability;

    /**
     * 需求描述
     */
    private String description;

    /**
     * 需求的截止日期，deadline
     */
    private Long deadline;

    /**
     * 需求预算 - 金额
     */
    private String budget;

    /**
     * 需求状态
     * @see com.seahigh.tutorheroes.order.constant.demand.DemandStatusEnum
     */
    private String status;

}
