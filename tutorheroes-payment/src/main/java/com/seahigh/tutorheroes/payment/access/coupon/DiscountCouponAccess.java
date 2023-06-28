package com.seahigh.tutorheroes.payment.access.coupon;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.payment.access.mapper.coupon.DiscountCouponMapper;
import com.seahigh.tutorheroes.payment.model.coupon.DiscountCoupon;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@Repository
public class DiscountCouponAccess {
    @Resource
    private DiscountCouponMapper discountCouponMapper;

    private final BaseQueryWrapperFactory<DiscountCoupon> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    public DiscountCoupon createNew(DiscountCoupon discountCoupon) {
        discountCouponMapper.insert(discountCoupon);
        return discountCoupon;
    }

    public DiscountCoupon retrieveDiscountCoupon(Integer rate, Integer maximumAmount) {
        QueryWrapper<DiscountCoupon> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("rate", rate);
        queryWrapper.eq("maximum_amount", maximumAmount);
        return discountCouponMapper.selectOne(queryWrapper);
    }

    public List<DiscountCoupon> retrieveDiscountCoupon(List<Long> ids) {
        return discountCouponMapper.selectBatchIds(ids);
    }

    public DiscountCoupon retrieveDiscountCoupon(Long id) {
        return discountCouponMapper.selectById(id);
    }

    public Boolean update(DiscountCoupon discountCoupon) {
        return discountCouponMapper.updateById(discountCoupon) > 0;
    }

    public Page<DiscountCoupon> retrieveDiscountCouponPage(PageDTO pageDTO) {
        Page<DiscountCoupon> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());
        QueryWrapper<DiscountCoupon> queryWrapper = queryWrapperFactory.getQueryWrapper();
        return discountCouponMapper.selectPage(page, queryWrapper);
    }
}
