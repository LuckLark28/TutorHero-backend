package com.seahigh.tutorheroes.demand.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;

public class Demand extends BaseModel {

        /**
        * 需求的 uuid
        */
        private String demandUuid;

        /**
         * 需求的发布者
         */
        private String userUuid;

        /**
         * 需求的类别
         */
        private String category;

        /**
         * 需求的能力编码
         */
        private String abilityCode;

        /**
         * 学校 uuid
         */
        private String universityUuid;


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
        private String attachment;

        /**
        * 需求预算
        */
        private Double budget;

        /**
         * 交付时间
         */
        private Long timeToDeliver;

        /**
         * 需求状态, 0: 等待招标, 1: 成功招标, 2: 超时
        */
        private Integer status;

}
