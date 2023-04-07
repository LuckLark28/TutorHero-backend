package com.seahigh.tutorheroes.demand.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;

public class Offer extends BaseModel {

        /*
        * 报价的 id, 雪花算法生成
        */

        /**
        * 报价的发布者
        */
        private String tutorId;

        /**
        * 报价的需求
        */
        private Long demandId;

        /**
         * 对应的 service
         */
        private Long serviceId;

        /**
        * 报价的价格
        */
        private Double price;

        /**
        * 报价的描述
        */
        private String description;

        /**
        * 交付时间
        */
        private Long timeToDeliver;

        /**
         * 报价状态, 0: 等待成交, 1: 成功成交, 2: 成交失败
         */
        private Integer status;



}
