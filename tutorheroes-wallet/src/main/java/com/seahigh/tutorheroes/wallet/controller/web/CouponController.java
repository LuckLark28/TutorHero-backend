package com.seahigh.tutorheroes.wallet.controller.web;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.wallet.VO.CouponUserVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.wallet.constant.UserCouponStatusEnum;
import com.seahigh.tutorheroes.wallet.service.coupon.CouponService;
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
        return ServerResponseEntity.success(couponService.exchangeCouponUserMap(couponUserMapId, AuthUserContext.get().getId()));
    }
}
