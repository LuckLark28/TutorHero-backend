package com.seahigh.tutorheroes.remote.order.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/5/18
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OrderBasicInfoVO extends BaseVO {
    /**
     * 需求投标的 id
     */
    private Long bidId;

    /**
     * 定制化报价的 id
     */
    private Long offerId;

    /**
     * 对应服务商品的 id
     */
    private Long serviceGoodsId;

    /**
     * 订单的客户id
     */
    private Long customerId;

    /**
     * 订单的导师id
     */
    private Long tutorId;

    /**
     * @see com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum
     */
    private Integer status;

    /**
     * 订单关闭时间
     */
    private Long timeClosed;

    /**
     * 订单金额
     */
    private String price;

    /**
     * 订单的服务费
     */
    private String serviceFee;

    /**
     * 使用优惠券以后的优惠价格
     */
    private String discountAmount;

}
