package com.seahigh.tutorheroes.demand.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DemandVO extends BaseVO {

    /**
     * 需求的发布者 // TODO 到时候变成userBasicInfoVO
     */
    private Long userId;

    /**
     * 需求的类别, 0: 课程辅导, 1: 作业辅导，2: 文书代写，3: 考前复习，4: 修改简历
     */
    private String type;

    /**
     * 需求需要的能力，即专业方向
     */
    private CourseCategoryVO ability;

    /**
     * 学校信息
     */
    private UniversityBasicInfoVO university;

    /**
     * 课程编号
     */
    private String courseCode;


    /**
     * 需求描述
     */
    private String description;

    /**
     * 相关附件的URL，最多5个
     */
    private List<String> attachments;

    /**
     * 需求的截止日期，deadline
     */
    private Long deadline;

    /**
     * 需求预算 - 货币种类
     *    0. CNY 1. USD 2. GBP etc
     */
    private String budgetCurrency;

    /**
     * 需求预算 - 金额
     */
    private String budgetMoney;

    /**
     * 需求状态, 0: 等待招标, 1: 成功招标, 2: 超时
     */
    private Integer status;
}
