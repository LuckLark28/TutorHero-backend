package com.seahigh.tutorheroes.remote.payment.feign;

import com.seahigh.tutorheroes.remote.payment.DTO.coupon.CouponUserMapDTO;
import com.seahigh.tutorheroes.remote.payment.DTO.coupon.UseCouponDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

import static com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX;

/**
 * @author wangyonggang
 * @date 2023/6/22
 * @description
 */
@FeignClient(value = "tutorheroes-payment",contextId = "coupon")
public interface CouponFeignClient {
    @PutMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/ore-use-coupon")
    String preUseCoupon(@RequestBody UseCouponDTO useCouponDTO);

    @PutMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/use-coupon")
    String useCoupon(@RequestParam("orderId") Long orderId);

    @GetMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/get-discount-amount")
    BigDecimal getDiscountAmount(@RequestParam("price") BigDecimal price, @RequestParam("serviceFee") BigDecimal serviceFee, @RequestParam("couponUserMapId") Long couponUserMapId);

    @PostMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/coupon")
    String giveCouponToUser(@RequestBody CouponUserMapDTO couponUserDTO);

    @PostMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/invite-coupon")
    String giveInviteCouponToUser(@RequestParam("userId") Long userId);
}
