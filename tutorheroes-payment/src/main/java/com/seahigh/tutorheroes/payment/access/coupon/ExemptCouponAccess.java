package com.seahigh.tutorheroes.payment.access.coupon;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.payment.access.mapper.coupon.ExemptCouponMapper;
import com.seahigh.tutorheroes.payment.model.coupon.ExemptCoupon;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@Repository
public class ExemptCouponAccess {
    @Resource
    private ExemptCouponMapper exemptCouponMapper;

    private final BaseQueryWrapperFactory<ExemptCoupon> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    public ExemptCoupon createNew(ExemptCoupon toSave) {
        exemptCouponMapper.insert(toSave);
        return toSave;
    }

    public ExemptCoupon retrieveExemptCoupon(Integer exemptType) {
        QueryWrapper<ExemptCoupon> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("type", exemptType);
        return exemptCouponMapper.selectOne(queryWrapper);
    }

    public List<ExemptCoupon> retrieveExemptCoupon(List<Long> ids) {
        return exemptCouponMapper.selectBatchIds(ids);
    }

    public ExemptCoupon retrieveExemptCoupon(Long id) {
        return exemptCouponMapper.selectById(id);
    }

    public Boolean update(ExemptCoupon toSave) {
        return exemptCouponMapper.updateById(toSave) > 0;
    }

    public Page<ExemptCoupon> retrieveExemptCouponPage(PageDTO pageDTO) {
        Page<ExemptCoupon> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());
        QueryWrapper<ExemptCoupon> queryWrapper = queryWrapperFactory.getQueryWrapper();
        return exemptCouponMapper.selectPage(page, queryWrapper);
    }
}
