package com.seahigh.tutorheroes.wallet.controller.web;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.wallet.VO.CouponUserVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.wallet.constant.UserCouponStatusEnum;
import com.seahigh.tutorheroes.wallet.service.coupon.CouponService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    public ServerResponseEntity<List<CouponUserVO>> getSelfCoupons(@RequestParam String status) {
        return couponService.getCouponsByUser(AuthUserContext.get().getId(), UserCouponStatusEnum.getByName(status));
    }
}
