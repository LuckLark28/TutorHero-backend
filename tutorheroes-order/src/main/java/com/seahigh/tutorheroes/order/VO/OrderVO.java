package com.seahigh.tutorheroes.order.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OrderVO extends BaseVO {
    /**
     * 需求的 id
     */
    private Long demandId;

    /**
     * 定制化报价的 id
     */
    private Long offerId;

    /**
     * 需求的标题, 从 demand 里面获取
     */
    private String demandTitle;

    /**
     * 报价的标题, 从 offer 里面获取
     */
    private CustomOfferVO customOffer;

    /**
     * 需求的标题, 从 demand 或 offer 里面获取
     */
    private ServiceGoodsBasicInfoVO serviceGoods;

    /**
     * 订单的客户
     */
    private UserPublicVO customerInfo;

    /**
     * 对应的 tutor
     */
    private UserPublicVO tutorInfo;

    /**
     * 订单的交付时间
     */
    private Long timeToDeliver;

    /**
     * @see com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum
     */
    private String status;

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
     * 使用优惠券优惠的价格
     */
    private String discountAmount;

}
