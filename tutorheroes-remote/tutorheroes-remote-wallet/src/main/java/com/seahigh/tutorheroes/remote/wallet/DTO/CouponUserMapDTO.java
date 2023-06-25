package com.seahigh.tutorheroes.remote.wallet.DTO;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@Data
public class CouponUserMapDTO {
    @NotNull(message = "用户 id 不能为空")
    private Long userId;

    @NotNull(message = "券 id 不能为空")
    private Long couponId;

    @NotNull(message = "过期时间不能为空")
    private Long timeExpired;
}
