package com.seahigh.tutorheroes.wallet.util;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.remote.wallet.VO.CouponUserVO;
import com.seahigh.tutorheroes.remote.wallet.model.Coupon;
import com.seahigh.tutorheroes.wallet.access.coupon.CouponUserMapAccess;
import com.seahigh.tutorheroes.wallet.access.coupon.DiscountCouponAccess;
import com.seahigh.tutorheroes.wallet.access.coupon.ExemptCouponAccess;
import com.seahigh.tutorheroes.wallet.access.coupon.TutorBonusCouponAccess;
import com.seahigh.tutorheroes.wallet.constant.CouponTypeEnum;
import com.seahigh.tutorheroes.wallet.constant.UserCouponStatusEnum;
import com.seahigh.tutorheroes.wallet.model.coupon.CouponUserMap;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/6/25
 * @description
 */
@Component
public class CouponBeanUtil {
    @Resource
    private DiscountCouponAccess discountCouponAccess;
    @Resource
    private ExemptCouponAccess exemptCouponAccess;
    @Resource
    private TutorBonusCouponAccess tutorBonusCouponAccess;
    public CouponUserVO mapModelToCouponUserVO(CouponUserMap couponUserMap, Coupon coupon) {
        CouponUserVO couponUserVO = BeanUtil.copyProperties(couponUserMap, CouponUserVO.class);
        couponUserVO.setCoupon(coupon);
        return couponUserVO;
    }

    public CouponUserVO _mapModelToCouponUserVO(CouponUserMap couponUserMap) {
        CouponUserVO couponUserVO = BeanUtil.copyProperties(couponUserMap, CouponUserVO.class);
        couponUserVO.setCoupon(_mapCouponUserMapToCoupon(couponUserMap));
        return couponUserVO;
    }

    public Coupon _mapCouponUserMapToCoupon(CouponUserMap couponUserMap) {
        switch (CouponTypeEnum.getByValue(couponUserMap.getCouponType())) {
            case DISCOUNT:
                return discountCouponAccess.retrieveDiscountCoupon(couponUserMap.getCouponId());
            case EXEMPT:
                return exemptCouponAccess.retrieveExemptCoupon(couponUserMap.getCouponId());
            case TUTOR_BONUS:
                return tutorBonusCouponAccess.retrieveTutorBonusCoupon(couponUserMap.getCouponId());
        }
        throw new TutorHeroesException("invalid coupon type");
    }
}
