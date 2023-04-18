package com.seahigh.tutorheroes.service.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.service.access.mapper.PricePackageFieldMapper;
import com.seahigh.tutorheroes.service.model.PricePackageField;
import com.seahigh.tutorheroes.service.model.ServicePricePackage;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/17
 * @description
 */
@Repository
public class PricePackageFieldAccess {
    @Resource
    private PricePackageFieldMapper pricePackageFieldMapper;

    private final BaseQueryWrapperFactory<PricePackageField> queryFactory = new BaseQueryWrapperFactory<>();

    public void insertBatch(List<PricePackageField> pricePackageFields) {
        pricePackageFields.forEach(e -> pricePackageFieldMapper.insert(e));
    }

    public List<PricePackageField> retrievePricePackageFieldsByPricePackageIds(List<Long> pricePackageIds) {
        QueryWrapper<PricePackageField> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("price_package_id", pricePackageIds);
        return pricePackageFieldMapper.selectList(queryWrapper);
    }
}
