package com.seahigh.tutorheroes.wallet.service.coupon;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.remote.wallet.DTO.UseCouponDTO;
import com.seahigh.tutorheroes.wallet.DTO.CouponDTO;
import com.seahigh.tutorheroes.wallet.DTO.CouponUserDTO;
import com.seahigh.tutorheroes.wallet.VO.CouponUserVO;
import com.seahigh.tutorheroes.wallet.access.coupon.CouponUserMapAccess;
import com.seahigh.tutorheroes.wallet.access.coupon.DiscountCouponAccess;
import com.seahigh.tutorheroes.wallet.access.coupon.ExemptCouponAccess;
import com.seahigh.tutorheroes.wallet.access.coupon.TutorBonusCouponAccess;
import com.seahigh.tutorheroes.wallet.constant.CouponTypeEnum;
import com.seahigh.tutorheroes.wallet.constant.UserCouponStatusEnum;
import com.seahigh.tutorheroes.wallet.model.coupon.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@Service
public class CouponService {
    @Resource
    private DiscountCouponAccess discountCouponAccess;
    @Resource
    private ExemptCouponAccess exemptCouponAccess;
    @Resource
    private TutorBonusCouponAccess tutorBonusCouponAccess;
    @Resource
    private CouponUserMapAccess couponUserMapAccess;

    public void create(CouponDTO couponDTO) {
        if (CouponTypeEnum.DISCOUNT.getValue().equals(couponDTO.getType())) {
            DiscountCoupon discountCoupon1 = discountCouponAccess.retrieveDiscountCoupon(couponDTO.getRate(), couponDTO.getMaximumAmount());
            if (discountCoupon1 != null) {
                throw new TutorHeroesException("已有相同效力的券存在！");
            }
            DiscountCoupon discountCoupon = BeanUtil.copyProperties(couponDTO, DiscountCoupon.class);
            discountCouponAccess.createNew(discountCoupon);
        } else if (CouponTypeEnum.EXEMPT.getValue().equals(couponDTO.getType())) {
            ExemptCoupon exemptCoupon = exemptCouponAccess.retrieveExemptCoupon(couponDTO.getExemptType());
            if (exemptCoupon != null) {
                throw new TutorHeroesException("已有相同效力的券存在！");
            }
            ExemptCoupon toSave = BeanUtil.copyProperties(couponDTO, ExemptCoupon.class);
            exemptCouponAccess.createNew(toSave);
        } else if (CouponTypeEnum.TUTOR_BONUS.getValue().equals(couponDTO.getType())) {
            TutorBonusCoupon tutorBonusCoupon = tutorBonusCouponAccess.retrieveTutorBonusCoupon(couponDTO.getRate(), couponDTO.getMaximumAmount());
            if (tutorBonusCoupon != null) {
                throw new TutorHeroesException("已有相同效力的券存在！");
            }
            TutorBonusCoupon toSave = BeanUtil.copyProperties(couponDTO, TutorBonusCoupon.class);
            tutorBonusCouponAccess.createNew(toSave);
        } else {
            throw new TutorHeroesException("券类型无效");
        }
    }

    public Boolean updateCoupon(CouponDTO couponDTO) {
        Boolean updated = false;
        if (CouponTypeEnum.DISCOUNT.getValue().equals(couponDTO.getType())) {
            DiscountCoupon discountCoupon = BeanUtil.copyProperties(couponDTO, DiscountCoupon.class);
            updated = discountCouponAccess.update(discountCoupon);
        } else if (CouponTypeEnum.EXEMPT.getValue().equals(couponDTO.getType())) {
            ExemptCoupon toSave = BeanUtil.copyProperties(couponDTO, ExemptCoupon.class);
            updated = exemptCouponAccess.update(toSave);
        } else if (CouponTypeEnum.TUTOR_BONUS.getValue().equals(couponDTO.getType())) {
            TutorBonusCoupon toSave = BeanUtil.copyProperties(couponDTO, TutorBonusCoupon.class);
            updated = tutorBonusCouponAccess.update(toSave);
        } else {
            throw new TutorHeroesException("券类型无效");
        }
        return updated;
    }

    public String giveCouponToUser(CouponUserDTO couponUserDTO) {
        CouponUserMap couponUserMap = BeanUtil.copyProperties(couponUserDTO, CouponUserMap.class);
        couponUserMapAccess.create(couponUserMap);
        return "OK";
    }

    public ServerResponseEntity<List<CouponUserVO>> getCouponsByUser(Long userId, UserCouponStatusEnum userCouponStatusEnum) {
        List<CouponUserMap> couponUserMaps = couponUserMapAccess.retrieveValidCoupons(userId, userCouponStatusEnum);
        Map<Integer, List<CouponUserMap>> couponTableIdMap = couponUserMaps.stream().collect(Collectors.groupingBy(CouponUserMap::getCouponType, Collectors.toList()));
        Map<Long, Coupon> couponIdMap = new HashMap<>();
        for (Map.Entry<Integer, List<CouponUserMap>> entry : couponTableIdMap.entrySet()) {
            List<Long> couponIds = entry.getValue().stream().map(CouponUserMap::getCouponId).collect(Collectors.toList());
            List<Coupon> coupons = new ArrayList<>();
            if (entry.getKey().equals(CouponTypeEnum.DISCOUNT.getValue())) {
                coupons.addAll(discountCouponAccess.retrieveDiscountCoupon(couponIds));
            } else if (entry.getKey().equals(CouponTypeEnum.EXEMPT.getValue())) {
                coupons.addAll(exemptCouponAccess.retrieveExemptCoupon(couponIds));
            } else if (entry.getKey().equals(CouponTypeEnum.TUTOR_BONUS.getValue())) {
                coupons.addAll(tutorBonusCouponAccess.retrieveTutorBonusCoupon(couponIds));
            }
            for (Coupon coupon : coupons) {
                couponIdMap.put(coupon.getId(), coupon);
            }
        }

        List<CouponUserVO> couponUserVOList = new ArrayList<>();
        for (CouponUserMap couponUserMap : couponUserMaps) {
            CouponUserVO couponUserVO = BeanUtil.copyProperties(couponUserMap, CouponUserVO.class);
            couponUserVO.setCoupon(couponIdMap.get(couponUserMap.getCouponId()));
            couponUserVOList.add(couponUserVO);
        }
        return ServerResponseEntity.success(couponUserVOList);

    }

    /**
     * 在生成订单时，如果要使用券，则会调用该接口，但是此券的 time_used 仍然为 0
     * @param useCouponDTO
     * @return
     */
    public String preUseCoupon(UseCouponDTO useCouponDTO) {
        CouponUserMap couponUserMap = couponUserMapAccess.retrieveCouponByOrderId(useCouponDTO.getOrderId());
        // 一个订单只能使用一个券
        if (couponUserMap != null) {
            couponUserMap.setOrderId(0L);
            couponUserMapAccess.updateUserCoupn(couponUserMap);
        }

        couponUserMap = new CouponUserMap();
        couponUserMap.setId(useCouponDTO.getUserCouponId());
        couponUserMap.setOrderId(useCouponDTO.getOrderId());
        if (couponUserMapAccess.updateUserCoupn(couponUserMap)) {
            return "OK";
        } else {
            throw new TutorHeroesException("使用失败!");
        }
    }

    public String useCoupon(Long orderId) {
        CouponUserMap couponUserMap = new CouponUserMap();
        couponUserMap.setOrderId(orderId);
        couponUserMap.setTimeUsed(TimeUtils.now());
        if (couponUserMapAccess.updateUserCoupn(couponUserMap)) {
            return "OK";
        } else {
            // TODO 报警
            throw new TutorHeroesException("使用失败");
        }
    }
}
