package com.seahigh.tutorheroes.payment.DTO.coupon;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@Data
public class CouponDTO {

    private Long id;

    @NotNull(message = "券的类型不能为空")
    private Integer couponType;

    @NotNull(message = "券的名称不能为空")
    private String name;

    private String description;

    private Integer rate;

    private Integer maximumAmount;

    private Integer exemptType;
}
