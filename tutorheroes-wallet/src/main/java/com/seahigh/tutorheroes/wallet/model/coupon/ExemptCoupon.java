package com.seahigh.tutorheroes.wallet.model.coupon;

import com.seahigh.tutorheroes.remote.wallet.model.Coupon;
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
     * @see com.seahigh.tutorheroes.wallet.constant.ExemptCouponType
     */
    private Integer exemptType;


}
