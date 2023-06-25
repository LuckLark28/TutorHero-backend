package com.seahigh.tutorheroes.order.DTO.demand;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class DemandDTO {

    /**
     * 需求的类别
     * @see com.seahigh.tutorheroes.remote.service.constant.BusinessTypeConstant
     */
    @NotNull(message = "type不能为空")
    private String businessType;

    /**
     * 需求的专业方向，-> University 服务里面的 CourseCategory 字段
     */
    @NotNull(message = "courseCategoryId不能为空")
    private Long courseCategoryId;

    /**
     * 需求描述
     */
    @NotNull(message = "description不能为空")
    private String description;

    /**
     * 相关附件的URL，最多5个，用逗号分隔
     */
    private List<String> fileUrl;

    /**
     * 学校 id
     */
    private Long universityId;

    /**
     * 课程编号
     */
    private String courseCode;

    /**
     * 需求的截止日期，deadline
     */
    private Long deadline;

    /**
     * 需求预算 - 金额
     */
    private BigDecimal budget;
}
