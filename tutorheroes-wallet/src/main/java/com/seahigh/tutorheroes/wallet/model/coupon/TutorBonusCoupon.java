package com.seahigh.tutorheroes.wallet.model.coupon;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TutorBonusCoupon extends Coupon {
    private Integer rate;

    /**
     * 最多折扣的金额
     */
    private Integer maximumAmount;
}
