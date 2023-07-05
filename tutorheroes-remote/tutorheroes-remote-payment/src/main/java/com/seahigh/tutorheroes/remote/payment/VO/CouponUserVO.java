package com.seahigh.tutorheroes.remote.payment.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import com.seahigh.tutorheroes.remote.payment.model.Coupon;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CouponUserVO extends BaseVO {
    private Coupon coupon;

    /**
     * 使用时间
     */
    private Long timeUsed;

    /**
     * 过期时间
     */
    private Long timeExpired;

    /**
     * 使用时对应订单的 id
     */
    private Long orderId;

    private String couponType;
}
