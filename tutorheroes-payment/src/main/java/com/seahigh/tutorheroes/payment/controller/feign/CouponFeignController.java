package com.seahigh.tutorheroes.payment.controller.feign;

import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.payment.constant.coupon.CouponTypeEnum;
import com.seahigh.tutorheroes.payment.service.coupon.CouponService;
import com.seahigh.tutorheroes.remote.payment.DTO.coupon.CouponUserMapDTO;
import com.seahigh.tutorheroes.remote.payment.DTO.coupon.UseCouponDTO;
import com.seahigh.tutorheroes.remote.payment.feign.CouponFeignClient;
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
        return couponService.getOrderCouponDiscount(price, serviceFee, couponUserMapId);
    }

    @Override
    public String giveCouponToUser(CouponUserMapDTO couponUserDTO) {
        return couponService.giveCouponToUser(couponUserDTO);
    }

    @Override
    public String giveInviteCouponToUser(Long userId) {
        CouponUserMapDTO couponUserMapDTO = new CouponUserMapDTO();
        couponUserMapDTO.setUserId(userId);
        couponUserMapDTO.setCouponId(1673652814233530370L);
        couponUserMapDTO.setCouponType(CouponTypeEnum.DISCOUNT.getValue());
        couponUserMapDTO.setTimeExpired(TimeUtils.now() + 30 * 86400);
        couponService.giveCouponToUser(couponUserMapDTO);
        return "OK";
    }
}
