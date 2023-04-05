package com.seahigh.tutorheroes.payment.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;

import java.io.Serializable;
import java.util.Date;


public class Payment extends BaseModel implements Serializable {
    private static final long serialVersionUID = 1L;

    // 分布式id的key 是做什么用的？
    public static final String DISTRIBUTED_ID_KEY = "tutorheroes-payment";

    /**
     * 支付单号
     */
    private Long paymentId;

    /**
     * 用户的uuid
     */
    private String userUuid;

    /**
     * 本次支付关联的订单号
     */
    private String orderId;

    /**
     * 外部订单流水号
     */
    private String bizPayNo;

    /**
     * 支付状态
     */
    private Integer paymentStatus;

    /**
     * 支付金额
     */
    private Double paymentAmount;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 回调内容
     */
    private String callbackContent;

    /**
     * 回调时间
     */
    private Date callbackTime;

    /**
     * 确认时间
     */
    private Date confirmTime;
}
