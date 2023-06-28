package com.seahigh.tutorheroes.payment.model.coupon;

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
public class ExemptCoupon extends Coupon {
    /**
     * 减免的类型
     * @see com.seahigh.tutorheroes.payment.constant.coupon.ExemptCouponType
     */
    private Integer exemptType;


}
