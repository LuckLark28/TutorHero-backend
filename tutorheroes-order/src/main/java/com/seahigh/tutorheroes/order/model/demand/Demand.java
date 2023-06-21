package com.seahigh.tutorheroes.order.model.demand;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import com.seahigh.tutorheroes.order.constant.demand.DemandStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class Demand extends BaseModel {
        
        /**
         * 需求的发布者
         */
        private Long userId;
        
        /**
         * 需求的类别
         * @see com.seahigh.tutorheroes.remote.service.constant.BusinessTypeConstant
         */
        private Integer businessType;
        
        /**
         * 需求的专业方向，-> University 服务里面的 CourseCategory 字段
         */
        private Long courseCategoryId;
        
        /**
         * 需求描述
         */
        private String description;
        
        /**
         * 相关附件的URL，最多5个，用逗号分隔
         */
        private String fileUrl;
        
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
        
        /**
         * 需求状态
         * @see DemandStatusEnum
        */
        private Integer status;
}
