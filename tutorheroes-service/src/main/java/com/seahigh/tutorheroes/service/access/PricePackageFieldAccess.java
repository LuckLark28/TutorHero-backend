package com.seahigh.tutorheroes.service.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.service.access.mapper.PricePackageFieldMapper;
import com.seahigh.tutorheroes.service.model.PricePackageField;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.ArrayList;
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
        if (pricePackageIds.isEmpty()) {
            return new ArrayList<>();
        }
        QueryWrapper<PricePackageField> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("price_package_id", pricePackageIds);
        return pricePackageFieldMapper.selectList(queryWrapper);
    }

    public void deleteBatchByPricePackageIds(List<Long> collect) {
        QueryWrapper<PricePackageField> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("price_package_id", collect);
        PricePackageField pricePackageField = new PricePackageField();
        pricePackageField.setTimeDeleted(TimeUtils.now());
        pricePackageFieldMapper.update(pricePackageField, queryWrapper);
    }

    public void updateFieldByPricePackageIdAndFieldCode(PricePackageField pricePackageField) {
        QueryWrapper<PricePackageField> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("price_package_id", pricePackageField.getPricePackageId());
        queryWrapper.eq("field_code", pricePackageField.getFieldCode());
        PricePackageField pricePackageField1 = new PricePackageField();
        pricePackageField1.setFieldValue(pricePackageField.getFieldValue());
        int update = pricePackageFieldMapper.update(pricePackageField1, queryWrapper);
        if (update == 0) {
            // 没有该字段，所以插入
            pricePackageFieldMapper.insert(pricePackageField);
        }
    }
}
