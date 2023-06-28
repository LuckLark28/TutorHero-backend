package com.seahigh.tutorheroes.payment.controller.backstage;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.payment.DTO.coupon.CouponDTO;
import com.seahigh.tutorheroes.payment.DTO.coupon.CouponQueryDTO;
import com.seahigh.tutorheroes.payment.constant.coupon.UserCouponStatusEnum;
import com.seahigh.tutorheroes.payment.service.coupon.CouponService;
import com.seahigh.tutorheroes.remote.payment.DTO.coupon.CouponUserMapDTO;
import com.seahigh.tutorheroes.remote.payment.VO.CouponUserVO;
import com.seahigh.tutorheroes.remote.payment.model.Coupon;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@RestController("BackstageCouponController")
@RequestMapping("/backstage/coupon")
public class CouponController {
    @Resource
    private CouponService couponService;

    @PostMapping
    public ServerResponseEntity<String> createNewCoupon(@Valid @RequestBody CouponDTO couponDTO) {
        couponService.create(couponDTO);
        return ServerResponseEntity.success("OK!");
    }

    @PutMapping
    public ServerResponseEntity<String> updateCoupon(@Valid @RequestBody CouponDTO couponDTO) {
        if (couponDTO.getId() == null) {
            return ServerResponseEntity.showFailMsg("id 不能为空");
        }
        if (couponService.updateCoupon(couponDTO)) {
            return ServerResponseEntity.success("OK");
        } else {
            return ServerResponseEntity.showFailMsg("更新失败，请重试!");
        }
    }

    @GetMapping
    public ServerResponseEntity<PageVO<Coupon>> getCouponPage(@Valid PageDTO pageDTO, CouponQueryDTO couponQueryDTO) {
        return ServerResponseEntity.success(couponService.getCouponPage(pageDTO, couponQueryDTO));
    }

    @PostMapping("coupon-hash")
    public ServerResponseEntity<String> generateCouponHash(@Valid @RequestBody CouponUserMapDTO couponDTO) {
        return ServerResponseEntity.success(couponService.generateCouponHash(couponDTO));
    }

    @GetMapping("/by-user")
    public ServerResponseEntity<List<CouponUserVO>> getSelfCoupons(@RequestParam Long userId, @RequestParam String status) {
        return ServerResponseEntity.success(couponService.getCouponsByUser(userId, UserCouponStatusEnum.getByName(status), null));
    }

}
