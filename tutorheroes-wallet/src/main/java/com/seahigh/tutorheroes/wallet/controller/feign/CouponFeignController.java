package com.seahigh.tutorheroes.wallet.controller.feign;

import com.seahigh.tutorheroes.remote.wallet.DTO.CouponUserMapDTO;
import com.seahigh.tutorheroes.remote.wallet.DTO.UseCouponDTO;
import com.seahigh.tutorheroes.remote.wallet.feign.CouponFeignClient;
import com.seahigh.tutorheroes.wallet.service.coupon.CouponService;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/6/22
 * @description
 */
@RestController
public class CouponFeignController implements CouponFeignClient {
    @Resource
    private CouponService couponService;

    @Override
    public String preUseCoupon(UseCouponDTO useCouponDTO) {
        return couponService.preUseCoupon(useCouponDTO);
    }

    @Override
    public String useCoupon(Long orderId) {
        return couponService.useCoupon(orderId);
    }

    @Override
    public BigDecimal getDiscountAmount(BigDecimal price, BigDecimal serviceFee, Long couponUserMapId) {
        return couponService.getCouponDiscount(price, serviceFee, couponUserMapId);
    }

    @Override
    public String giveCouponToUser(CouponUserMapDTO couponUserDTO) {
        return couponService.giveCouponToUser(couponUserDTO);
    }
}
