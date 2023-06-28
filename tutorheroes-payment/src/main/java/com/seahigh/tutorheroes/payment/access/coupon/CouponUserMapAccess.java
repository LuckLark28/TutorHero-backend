package com.seahigh.tutorheroes.payment.access.coupon;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.payment.access.mapper.coupon.CouponUserMapMapper;
import com.seahigh.tutorheroes.payment.constant.coupon.UserCouponStatusEnum;
import com.seahigh.tutorheroes.payment.model.coupon.CouponUserMap;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@Repository
public class CouponUserMapAccess {
    @Resource
    private CouponUserMapMapper couponUserMapMapper;

    private final BaseQueryWrapperFactory<CouponUserMap> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    public CouponUserMap create(CouponUserMap couponUserMap) {
        couponUserMapMapper.insert(couponUserMap);
        return couponUserMap;
    }

    public List<CouponUserMap> retrieveCouponsByUserId(Long userId, UserCouponStatusEnum userCouponStatusEnum, List<Integer> couponType) {
        QueryWrapper<CouponUserMap> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("user_id", userId);
        queryWrapper.in(couponType != null && couponType.size() != 0, "coupon_type", couponType);
        queryWrapper.eq(userCouponStatusEnum == UserCouponStatusEnum.NORMAL, "time_used", 0);
        queryWrapper.gt(userCouponStatusEnum == UserCouponStatusEnum.NORMAL, "time_expired", TimeUtils.now());
        queryWrapper.ne(userCouponStatusEnum == UserCouponStatusEnum.USED, "time_used", 0);
        queryWrapper.le(userCouponStatusEnum == UserCouponStatusEnum.EXPIRED, "time_expired", TimeUtils.now());
        return couponUserMapMapper.selectList(queryWrapper);
    }

    public Boolean updateUserCoupon(CouponUserMap couponUserMap) {
        return couponUserMapMapper.updateById(couponUserMap) > 0;
    }

    public CouponUserMap retrieveCouponByOrderId(Long orderId) {
        QueryWrapper<CouponUserMap> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("order_id", orderId);
        return couponUserMapMapper.selectOne(queryWrapper);
    }

    public CouponUserMap retrieveCouponUserMap(Long couponUserMapId) {
        return couponUserMapMapper.selectById(couponUserMapId);
    }
}
