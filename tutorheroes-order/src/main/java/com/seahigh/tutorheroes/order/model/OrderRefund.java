package com.seahigh.tutorheroes.order.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;

/**
 * @author wangyonggang
 * @date 2023/5/17
 * @description
 */
public class OrderRefund extends BaseModel {
    /*
        id 就是 订单 id
     */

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
