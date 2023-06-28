package com.seahigh.tutorheroes.wallet.DTO;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wangyonggang
 * @date 2023/6/27
 * @description
 */
@Data
public class CouponQueryDTO {
    @NotNull(message = "优惠券的类型不能为空")
    private Integer couponType;
}
