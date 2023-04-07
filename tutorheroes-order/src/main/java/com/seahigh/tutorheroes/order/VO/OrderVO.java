package com.seahigh.tutorheroes.order.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import com.seahigh.tutorheroes.remote.tutor.VO.TutorBasicInfoVO;
import com.seahigh.tutorheroes.remote.user.vo.UserPublicVO;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
public class OrderVO extends BaseVO {
    /**
     * 需求的 id
     */
    private Long demandId;
    /**
     * 需求的标题
     */
    private String demandTitle;

    /**
     * 订单的客户
     */
    private UserPublicVO customerInfo;

    /**
     * 对应的 tutor
     */
    private TutorBasicInfoVO tutorInfo;


    /**
     * 报价的 id
     */
    private Long offerId;

    /**
     * 报价的信息
     */
    private String offerMessage;

    /**
     * 订单的交付时间
     */
    private Long timeToDeliver;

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
    private Double price;

    /**
     * 订单的服务费
     */
    private Double serviceFee;

}
