package com.seahigh.tutorheroes.demand.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Demand extends BaseModel {

        /*
        * 需求的 uuid，用雪花算法生成
        */
        private Long id;

        /**
         * 需求的发布者
         */
        private Long userId;

        /**
         * 需求的类别, 0: 课程辅导, 1: 作业辅导，2: 文书代写，3: 考前复习，4: 修改简历
         */
        private String type;

        /**
         * 需求的专业方向，-> University 服务里面的 CourseCategory 字段
         */
        private String course_category_id;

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
        * 需求预算 - 货币种类
         *    1. CNY 2. USD 3. GBP etc
        */
        private Integer budgetCurrency;

        /**
         * 需求预算 - 金额
         */
        private Float budgetMoney;

        /**
         * 需求状态, 0: 等待招标, 1: 成功招标, 2: 超时
        */
        private Integer status;
}
