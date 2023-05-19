package com.seahigh.tutorheroes.order.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Data
@TableName(value = "`order`")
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
     * 订单的服务商品 id，这是一个冗余，因为可以从 demand 或者 offer 拿到
     */
    private Long serviceGoodsId;

    /**
     * 订单的 customer，这是一个 冗余，因为可以从 demand 或者 offer 拿到
     */
    private Long customerId;

    /**
     * 订单的tutor，这是一个 冗余，因为可以从 demand 或者 offer 拿到
     */
    private Long tutorId;

    /**
     * 订单的交付时间，这是一个冗余，因为可以从 demand 或者 offer 拿到
     */
    private Long timeToDeliver;

    /**
     * 订单状态，订单支付成功后:
     * 0. 待支付，
     * 1. 已支付，
     * 2. 订单交付
     * 3，订单 revision
     * 4，订单关闭
     * 5，订单发起退款
     * 6，订单退款成功
     * 7. 订单超时失败
     */
    private Integer status;


    /**
     * 订单金额
     */
    private BigDecimal price;

    /**
     * 服务费
     */
    private BigDecimal serviceFee;


    /**
     * 订单支付时间
     */
    private Long payTime;

    /**
     * 订单完成时间
     */
    private Long timeClosed;
}
