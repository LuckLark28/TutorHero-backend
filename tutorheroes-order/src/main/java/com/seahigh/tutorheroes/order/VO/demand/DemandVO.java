package com.seahigh.tutorheroes.order.VO.demand;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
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
     * 需求的发布者
     */
    private Long userId;

    private UserPublicVO userBasicInfo;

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
    private List<String> fileUrls;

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
