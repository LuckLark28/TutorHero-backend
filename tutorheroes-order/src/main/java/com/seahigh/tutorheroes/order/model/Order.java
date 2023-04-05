package com.seahigh.tutorheroes.order.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;

public class Order extends BaseModel {

    /**
     * 订单id
     */
    private String id;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 订单状态
     */
    private Integer status;

    /**
     * 订单类型
     */
    private Integer type;

    /**
     * 订单金额
     */
    private Integer amount;

    /**
     * 订单创建时间
     */
    private Long createTime;

    /**
     * 订单支付时间
     */
    private Long payTime;

    /**
     * 订单完成时间
     */
    private Long finishTime;

    /**
     * 订单取消时间
     */
    private Long cancelTime;

    /**
     * 订单退款时间
     */
    private Long refundTime;

    /**
     * 订单退款金额
     */
    private Integer refundAmount;

    /**
     * 订单退款原因
     */
    private String refundReason;

    /**
     * 订单退款备注
     */
    private String refundRemark;

    /**
     * 订单退款状态
     */
    private Integer refundStatus;

    /**
     * 订单退款类型
     */
    private Integer refundType;

    /**
     * 订单退款流水号
     */
    private String refundNo;

    /**
     * 订单退款流水号
     */
    private String refundChannel;

    /**
     * 订单退款流水号
     */
    private String refundChannelNo;

    /**
     * 订单退款流水号
     */
    private String refundChannelMsg;

    /**
     * 订单退款流水号
     */
    private String refundChannelErrCode;

    /**
     * 订单退款流水号
     */
    private String refundChannelErrMsg;

    /**
     * 订单退款流水号
     */
    private String refundChannelSubErrCode;

    /**
     * 订单退款流水号
     */
    private String refundChannelSubErrMsg;

    /**
     * 订单退款流水号
     */
    private String refundChannelSubMsg;

    /**
     * 订单退款流水号
     */
    private String refundChannelSubCode;


}
