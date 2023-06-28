package com.seahigh.tutorheroes.payment.model.coupon;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CouponUserMap extends BaseModel {
    /**
     * 用户 id
     */
    private Long userId;

    /**
     * 券的 id
     */
    private Long couponId;

    /**
     * 对应券表
     */
    private Integer couponType;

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

}
