package com.seahigh.tutorheroes.wallet.access.coupon;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.remote.wallet.model.Coupon;
import com.seahigh.tutorheroes.wallet.access.mapper.TutorBonusCouponMapper;
import com.seahigh.tutorheroes.wallet.model.coupon.TutorBonusCoupon;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@Repository
public class TutorBonusCouponAccess {
    @Resource
    private TutorBonusCouponMapper tutorBonusCouponMapper;

    private final BaseQueryWrapperFactory<TutorBonusCoupon> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    public TutorBonusCoupon retrieveTutorBonusCoupon(Integer rate, Integer maximumAmount) {
        QueryWrapper<TutorBonusCoupon> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("rate", rate);
        queryWrapper.eq("maximum_amount", maximumAmount);
        return tutorBonusCouponMapper.selectOne(queryWrapper);
    }

    public List<TutorBonusCoupon> retrieveTutorBonusCoupon(List<Long> ids) {
        return tutorBonusCouponMapper.selectBatchIds(ids);

    }

    public TutorBonusCoupon retrieveTutorBonusCoupon(Long id) {
        return tutorBonusCouponMapper.selectById(id);
    }

    public TutorBonusCoupon createNew(TutorBonusCoupon toSave) {
        tutorBonusCouponMapper.insert(toSave);
        return toSave;
    }

    public Boolean update(TutorBonusCoupon toSave) {
        return tutorBonusCouponMapper.updateById(toSave) > 0;
    }

    public Page<TutorBonusCoupon> retrieveTutorBonusCouponPage(PageDTO pageDTO) {
        Page<TutorBonusCoupon> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());
        QueryWrapper<TutorBonusCoupon> queryWrapper = queryWrapperFactory.getQueryWrapper();
        return tutorBonusCouponMapper.selectPage(page, queryWrapper);
    }
}
