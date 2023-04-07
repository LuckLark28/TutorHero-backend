package com.seahigh.tutorheroes.order.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class Order extends BaseModel {

    /*
      订单id, 用雪花算法生成
     */

    /**
     * 需求的 id
     */
    private Long demandId;

    /**
     * 报价的 id
     */
    private Long offerId;

    /**
     * 订单的发布者
     */
    private Long customerId;

    /**
     * 订单的接受者
     */
    private Long tutorId;

    /**
     * 订单的交付时间
     */
    private Long timeToDeliver;

    /**
     * 订单状态，订单支付成功后: 1，订单交付: 2，订单 revision: 3，订单关闭: 4，订单发起退款: 5，订单退款成功: 6
     */
    private Integer status;


    /**
     * 订单金额
     */
    private Double price;

    /**
     * 服务费
     */
    private Double serviceFee;


    /**
     * 订单支付时间
     */
    private Long payTime;

    /**
     * 订单完成时间
     */
    private Long timeClosed;

    /**
     * 订单取消时间
     */
    private Long timeCancelled;

    /**
     * 订单退款时间
     */
    private Long refundTime;

    /**
     * 订单退款金额
     */
    private Integer refundAmount;

    /**
     * 订单退款原因 由用户填写
     */
    private String refundReason;

    /**
     * 订单退款备注
     */
    private String refundRemark;

}
