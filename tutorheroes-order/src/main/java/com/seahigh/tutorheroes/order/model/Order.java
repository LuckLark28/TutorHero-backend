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
     * 需求竞价的 id
     */
//    private Long bidId;

    /**
     * 报价的 id
     */
    private Long offerId;

    /**
     * 订单的服务商品 id，这是一个冗余，因为可以从 bid 或者 offer 拿到
     */
    private Long serviceGoodsId;

    /**
     * 订单的 customer，这是一个 冗余，因为可以从 bid 或者 offer 拿到
     */
    private Long customerId;

    /**
     * 订单的tutor，这是一个 冗余，因为可以从 bid 或者 offer 拿到
     */
    private Long tutorId;

    /**
     * 订单的交付时间，这是一个冗余，因为可以从 bid 或者 offer 拿到
     */
    private Long timeToDeliver;

    /**
     * 订单状态，订单支付成功后:
     * @see com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum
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
     * (使用优惠券等)抵扣的价格
     */
    private BigDecimal discountAmount;

    /**
     * 订单完成时间
     */
    private Long timeClosed;
}
