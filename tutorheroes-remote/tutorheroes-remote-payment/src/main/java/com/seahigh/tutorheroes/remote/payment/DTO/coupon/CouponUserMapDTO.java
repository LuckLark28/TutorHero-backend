package com.seahigh.tutorheroes.remote.payment.DTO.coupon;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@Data
public class CouponUserMapDTO {
    private Long userId;

    @NotNull(message = "券 id 不能为空")
    private Long couponId;

    @NotNull(message = "券的类型不能为空")
    private Integer couponType;

    @NotNull(message = "过期时间不能为空")
    private Long timeExpired;
}
