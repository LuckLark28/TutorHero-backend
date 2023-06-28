package com.seahigh.tutorheroes.remote.payment.DTO.coupon;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/6/22
 * @description
 */
@Data
public class UseCouponDTO {
    private Long orderId;

    private Long userCouponId;
}
