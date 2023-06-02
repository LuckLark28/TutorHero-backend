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
     * 需求的 id
     */
    private Long demandId;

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
     * 订单状态，订单支付成功后: 1，订单交付: 2，订单 revision: 3，订单关闭: 4，订单发起退款: 5，订单退款成功: 6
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

}
