package com.seahigh.tutorheroes.order.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;

public class OrderRate extends BaseModel {
    /**
     * 评论id
     */
    private Long id;

    /**
     * 订单id
     */
    private String orderId;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价评分
     */
    private Integer score;

    // TODO 想要加上一些 tag，比如：态度好，教学好，沟通好，态度差，教学差，沟通差
}
