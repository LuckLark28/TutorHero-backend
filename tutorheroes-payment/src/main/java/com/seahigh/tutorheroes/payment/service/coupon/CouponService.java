package com.seahigh.tutorheroes.payment.service.coupon;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.payment.DTO.coupon.CouponDTO;
import com.seahigh.tutorheroes.payment.DTO.coupon.CouponQueryDTO;
import com.seahigh.tutorheroes.payment.access.coupon.CouponUserMapAccess;
import com.seahigh.tutorheroes.payment.access.coupon.DiscountCouponAccess;
import com.seahigh.tutorheroes.payment.access.coupon.ExemptCouponAccess;
import com.seahigh.tutorheroes.payment.access.coupon.TutorBonusCouponAccess;
import com.seahigh.tutorheroes.payment.constant.coupon.CouponTypeEnum;
import com.seahigh.tutorheroes.payment.constant.coupon.ExemptCouponType;
import com.seahigh.tutorheroes.payment.constant.coupon.UserCouponStatusEnum;
import com.seahigh.tutorheroes.payment.model.coupon.CouponUserMap;
import com.seahigh.tutorheroes.payment.model.coupon.DiscountCoupon;
import com.seahigh.tutorheroes.payment.model.coupon.ExemptCoupon;
import com.seahigh.tutorheroes.payment.model.coupon.TutorBonusCoupon;
import com.seahigh.tutorheroes.payment.util.CouponBeanUtil;
import com.seahigh.tutorheroes.remote.payment.DTO.coupon.CouponUserMapDTO;
import com.seahigh.tutorheroes.remote.payment.DTO.coupon.UseCouponDTO;
import com.seahigh.tutorheroes.remote.payment.VO.CouponUserVO;
import com.seahigh.tutorheroes.remote.payment.model.Coupon;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@Service
@Slf4j
public class CouponService {
    @Resource
    private DiscountCouponAccess discountCouponAccess;
    @Resource
    private ExemptCouponAccess exemptCouponAccess;
    @Resource
    private TutorBonusCouponAccess tutorBonusCouponAccess;
    @Resource
    private CouponUserMapAccess couponUserMapAccess;
    @Resource
    private CouponBeanUtil couponBeanUtil;

    public void create(CouponDTO couponDTO) {
        log.info(couponDTO.toString());
        if (CouponTypeEnum.DISCOUNT.getValue().equals(couponDTO.getCouponType())) {
            DiscountCoupon discountCoupon1 = discountCouponAccess.retrieveDiscountCoupon(couponDTO.getRate(), couponDTO.getMaximumAmount());
            if (discountCoupon1 != null) {
                throw new TutorHeroesException("已有相同效力的券存在！");
            }
            DiscountCoupon discountCoupon = BeanUtil.copyProperties(couponDTO, DiscountCoupon.class);
            log.info(discountCoupon.toString());
            discountCouponAccess.createNew(discountCoupon);
        } else if (CouponTypeEnum.EXEMPT.getValue().equals(couponDTO.getCouponType())) {
            ExemptCoupon exemptCoupon = exemptCouponAccess.retrieveExemptCoupon(couponDTO.getExemptType());
            if (exemptCoupon != null) {
                throw new TutorHeroesException("已有相同效力的券存在！");
            }
            ExemptCoupon toSave = BeanUtil.copyProperties(couponDTO, ExemptCoupon.class);
            toSave.setExemptType(couponDTO.getExemptType());
            exemptCouponAccess.createNew(toSave);
        } else if (CouponTypeEnum.TUTOR_BONUS.getValue().equals(couponDTO.getCouponType())) {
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
        if (CouponTypeEnum.DISCOUNT.getValue().equals(couponDTO.getCouponType())) {
            DiscountCoupon discountCoupon = BeanUtil.copyProperties(couponDTO, DiscountCoupon.class);
            updated = discountCouponAccess.update(discountCoupon);
        } else if (CouponTypeEnum.EXEMPT.getValue().equals(couponDTO.getCouponType())) {
            ExemptCoupon toSave = BeanUtil.copyProperties(couponDTO, ExemptCoupon.class);
            updated = exemptCouponAccess.update(toSave);
        } else if (CouponTypeEnum.TUTOR_BONUS.getValue().equals(couponDTO.getCouponType())) {
            TutorBonusCoupon toSave = BeanUtil.copyProperties(couponDTO, TutorBonusCoupon.class);
            updated = tutorBonusCouponAccess.update(toSave);
        } else {
            throw new TutorHeroesException("券类型无效");
        }
        return updated;
    }

    public String giveCouponToUser(CouponUserMapDTO couponUserDTO) {
        CouponUserMap couponUserMap = BeanUtil.copyProperties(couponUserDTO, CouponUserMap.class);
        couponUserMapAccess.create(couponUserMap);
        return "OK";
    }

    public List<CouponUserVO> getCouponsByUser(Long userId, UserCouponStatusEnum userCouponStatusEnum, List<Integer> couponType) {
        List<CouponUserMap> couponUserMaps = couponUserMapAccess.retrieveCouponsByUserId(userId, userCouponStatusEnum, couponType);
        if (couponUserMaps.size() == 0) {
            return Collections.emptyList();
        }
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
        return couponUserVOList;

    }

    /**
     * 在生成订单时，如果要使用券，则会调用该接口，但是此券的 time_used 仍然为 0
     * @param useCouponDTO orderId, userCouponId
     * @return OK if success
     */
    @Transactional(rollbackFor = Exception.class)
    public String preUseCoupon(UseCouponDTO useCouponDTO) {
        CouponUserMap couponUserMap = couponUserMapAccess.retrieveCouponByOrderId(useCouponDTO.getOrderId());
        // 一个订单只能使用一个券
        if (couponUserMap != null) {
            if (Objects.equals(couponUserMap.getOrderId(), useCouponDTO.getOrderId())) {
                return "OK";
            } else {
                couponUserMap.setOrderId(0L);
                couponUserMapAccess.updateUserCoupon(couponUserMap);
            }
        }

        couponUserMap = new CouponUserMap();
        couponUserMap.setId(useCouponDTO.getUserCouponId());
        couponUserMap.setOrderId(useCouponDTO.getOrderId());
        if (!couponUserMapAccess.updateUserCoupon(couponUserMap)) {
            throw new TutorHeroesException("使用失败!");
        }
        return "OK";
    }

    public String useCoupon(Long orderId) {
        CouponUserMap couponUserMap = couponUserMapAccess.retrieveCouponByOrderId(orderId);
        couponUserMap.setTimeUsed(TimeUtils.now());
        if (!couponUserMapAccess.updateUserCoupon(couponUserMap)) {
            throw new TutorHeroesException("使用失败");
        }
        return "OK";
    }

    public CouponUserVO getCouponUserMap(Long couponUserMapId) {
        CouponUserMap couponUserMap = couponUserMapAccess.retrieveCouponUserMap(couponUserMapId);
        return couponBeanUtil._mapModelToCouponUserVO(couponUserMap);
    }
//
    public Coupon getCouponByCouponUserMapId(Long couponUserMapId) {
        CouponUserMap couponUserMap = couponUserMapAccess.retrieveCouponUserMap(couponUserMapId);
        return couponBeanUtil._mapCouponUserMapToCoupon(couponUserMap);
    }

    //. 只考虑客户订单成交付款时，计算优惠抵扣的金额
    public BigDecimal getOrderCouponDiscount(BigDecimal price, BigDecimal serviceFee, Long couponUserMapId) {
        CouponUserMap couponUserMap = couponUserMapAccess.retrieveCouponUserMap(couponUserMapId);
        if (couponUserMap.getTimeExpired() < TimeUtils.now()) {
            throw new TutorHeroesException("该券已过期");
        }
        switch (CouponTypeEnum.getByValue(couponUserMap.getCouponType())) {
            case DISCOUNT:
                DiscountCoupon discountCoupon = discountCouponAccess.retrieveDiscountCoupon(couponUserMap.getCouponId());
                BigDecimal maxDiscountAmount = BigDecimal.valueOf(discountCoupon.getMaximumAmount());
                BigDecimal radio = BigDecimal.valueOf(discountCoupon.getRate()).divide(BigDecimal.valueOf(100), 2, RoundingMode.UNNECESSARY);
                BigDecimal tmpDiscount = price.subtract(price.multiply(radio));
                if (maxDiscountAmount.compareTo(tmpDiscount) < 0) {
                    return maxDiscountAmount;
                } else {
                    return tmpDiscount;
                }
            case EXEMPT:
                ExemptCoupon exemptCoupon = exemptCouponAccess.retrieveExemptCoupon(couponUserMap.getCouponId());
                if (ExemptCouponType.getByValue(exemptCoupon.getExemptType()) == ExemptCouponType.SERVICE_FEE) {
                    return serviceFee;
                }
                throw new TutorHeroesException("暂不支持该类型的券");
            case TUTOR_BONUS:
                throw new TutorHeroesException("暂不支持该类型的券");
        }
        return null;
    }

    public PageVO<Coupon> getCouponPage(PageDTO pageDTO, CouponQueryDTO couponQueryDTO) {
        PageVO<Coupon> pageVO = new PageVO<>();
        Page<? extends Coupon> page;
        switch (CouponTypeEnum.getByValue(couponQueryDTO.getCouponType())) {
            case DISCOUNT:
                page = discountCouponAccess.retrieveDiscountCouponPage(pageDTO);
                break;
            case EXEMPT:
                page = exemptCouponAccess.retrieveExemptCouponPage(pageDTO);
                break;
            case TUTOR_BONUS:
                page = tutorBonusCouponAccess.retrieveTutorBonusCouponPage(pageDTO);
                break;
            default:
                throw new TutorHeroesException("暂不支持该类型的券");
        }
        pageVO.setTotal(page.getTotal());
        pageVO.setCurrent(page.getCurrent());
        List<Coupon> collect = page.getRecords().stream().map(e -> (Coupon) e).collect(Collectors.toList());
        pageVO.setList(collect);
        return pageVO;
    }

    public String generateCouponHash(CouponUserMapDTO couponUserMapDTO) {
        Coupon coupon;
        switch (CouponTypeEnum.getByValue(couponUserMapDTO.getCouponType())) {
            case DISCOUNT:
                coupon = discountCouponAccess.retrieveDiscountCoupon(couponUserMapDTO.getCouponId());
                break;
            case EXEMPT:
                coupon = exemptCouponAccess.retrieveExemptCoupon(couponUserMapDTO.getCouponId());
                break;
            case TUTOR_BONUS:
                coupon = tutorBonusCouponAccess.retrieveTutorBonusCoupon(couponUserMapDTO.getCouponId());
                break;
            default:
                throw new TutorHeroesException("暂不支持该类型的券");
        }
        if (coupon == null)
            throw new TutorHeroesException("券不存在");

        CouponUserMap couponUserMap = BeanUtil.copyProperties(couponUserMapDTO, CouponUserMap.class);
        couponUserMapAccess.create(couponUserMap);

        return Long.toString(couponUserMap.getId(), 36);
    }

    public String exchangeCouponUserMap(long couponUserMapId, Long userId) {
        CouponUserMap couponUserMap = new CouponUserMap();
        couponUserMap.setId(couponUserMapId);
        couponUserMap.setUserId(userId);
        couponUserMap.setTimeExpired(TimeUtils.now() + 86400 * 30);
        if (couponUserMapAccess.updateUserCoupon(couponUserMap)) {
            return "OK";
        } else {
            throw new TutorHeroesException("兑换失败");
        }
    }
}
