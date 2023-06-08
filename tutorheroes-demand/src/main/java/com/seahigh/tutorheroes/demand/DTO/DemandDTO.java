package com.seahigh.tutorheroes.demand.DTO;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class DemandDTO {

    /**
     * 需求的类别, 0: 课程辅导, 1: 作业辅导，2: 文书代写，3: 考前复习，4: 修改简历
     */
    @NotNull(message = "type不能为空")
    private String type;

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
    @NotNull(message = "fileUrl不能为空")
    private List<String> fileUrl;

    /**
     * 学校 id
     */
    @NotNull(message = "universityId不能为空")
    private Long universityId;

    /**
     * 课程编号
     */
    @NotNull(message = "courseCode不能为空")
    private String courseCode;

    /**
     * 需求的截止日期，deadline
     */
    @NotNull(message = "deadline不能为空")
    private Long deadline;

    /**
     * 需求预算 - 货币种类
     *    0. CNY 1. USD 2. GBP etc
     */
    @NotNull(message = "budgetCurrency不能为空")
    private Integer budgetCurrency;

    /**
     * 需求预算 - 金额
     */
    @NotNull(message = "budgetMoney不能为空")
    private BigDecimal budgetMoney;
}
