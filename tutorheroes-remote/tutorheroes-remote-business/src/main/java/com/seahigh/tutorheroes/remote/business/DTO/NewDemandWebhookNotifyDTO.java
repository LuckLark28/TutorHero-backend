package com.seahigh.tutorheroes.remote.business.DTO;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/7/27
 * @description
 */
@Data
public class NewDemandWebhookNotifyDTO {

    /**
     * 需求的类别
     * @see com.seahigh.tutorheroes.common.constants.BusinessTypeEnum
     */
    private Integer businessType;

    private String courseCategoryName;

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
    private BigDecimal budget;

}
