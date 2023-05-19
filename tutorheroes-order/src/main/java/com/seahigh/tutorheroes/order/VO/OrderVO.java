package com.seahigh.tutorheroes.order.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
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
    private String offerMessage;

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
    private TutorBasicInfoVO tutorInfo;

    /**
     * 订单的交付时间
     */
    private Long timeToDeliver;

    /**
     * 订单状态，订单支付成功后: 1，订单交付: 2，订单 revision: 3，订单关闭: 4，订单发起退款: 5，订单退款成功: 6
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

}
