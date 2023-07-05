package com.seahigh.tutorheroes.payment.controller.web.coupon;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.payment.constant.coupon.UserCouponStatusEnum;
import com.seahigh.tutorheroes.payment.service.coupon.CouponService;
import com.seahigh.tutorheroes.remote.payment.VO.CouponUserVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@RestController
@RequestMapping("/coupon")
public class CouponController {
    @Resource
    private CouponService couponService;

    @GetMapping("/self")
    public ServerResponseEntity<List<CouponUserVO>> getSelfCoupons(@RequestParam String status, @RequestParam(required = false) List<Integer> couponType) {
        return ServerResponseEntity.success(couponService.getCouponsByUser(AuthUserContext.get().getId(), UserCouponStatusEnum.getByName(status), couponType));
    }

    @PostMapping("/coupon-code")
    public ServerResponseEntity<String> generateCouponCode(@RequestParam String couponCode) {
        long couponUserMapId = Long.parseLong(couponCode, 0, couponCode.length(), 36);
        couponService.redeemCouponUserMap(couponUserMapId, AuthUserContext.get().getId());
        return ServerResponseEntity.success("OK");
    }

    @PostMapping("/tutor-use-coupon")
    public ServerResponseEntity<String> tutorUseBonusCoupon(@RequestParam Long couponUserMapId, @RequestParam Long paymentId) {
        couponService.tutorUseBonusCoupon(couponUserMapId, paymentId);
        return ServerResponseEntity.success("OK");
    }
}
