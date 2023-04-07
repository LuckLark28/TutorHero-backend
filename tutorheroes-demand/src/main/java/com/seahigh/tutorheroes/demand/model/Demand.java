package com.seahigh.tutorheroes.demand.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class Demand extends BaseModel {

        /*
        * 需求的 uuid，用雪花算法生成
        */

        /**
         * 需求的发布者
         */
        private Long userId;

        /**
         * 需求的类别, 0: 课程辅导, 1: 作业辅导，2: 文书代写，3: 考前复习，4: 修改简历
         */
        private String category;

        /**
         * 需求的能力编码, 64 位的二进制能力编码
         */
        private String abilityCode;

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
         * 相关附件的URL，最多5个，用逗号分隔
         */
        private String attachments;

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
