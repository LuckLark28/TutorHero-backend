package com.seahigh.tutorheroes.activity.model;

public class Activity {
    /**
     * 订单日志 id
     */
    private String id;

    /**
     * 订单 id
     */
    private String orderId;

    /**
     * 标题
     */
    private String title;

    /**
     * 日志内容
     */
    private String content;

    /**
     * TODO 重新再看
     * 日志类型, 1: 订单创建, 2: 订单支付, 3: 交付记录, 4: 视频会议, 5: 订单退款
     */
    private Integer type;
}
