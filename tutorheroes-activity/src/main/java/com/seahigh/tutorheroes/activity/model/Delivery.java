package com.seahigh.tutorheroes.activity.model;

public class Delivery {

    /**
     * 订单id
     */
    private String orderId;

    /**
     * 交付记录 内容
     */
    private String content;

    /**
     * 交付记录 附件的url，最多5个，用逗号分割
     */
    private String attachmentUrl;

    /**
     * 是否确认收到
     */
    private Boolean confirmDelivered;


}
