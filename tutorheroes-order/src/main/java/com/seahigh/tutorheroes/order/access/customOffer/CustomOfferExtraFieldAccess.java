package com.seahigh.tutorheroes.order.access.customOffer;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.order.access.mapper.CustomOfferExtraFieldMapper;
import com.seahigh.tutorheroes.order.model.customeOffer.CustomOfferExtraField;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/7
 * @description
 */
@Repository
public class CustomOfferExtraFieldAccess {
    @Resource
    private CustomOfferExtraFieldMapper customOfferExtraFieldMapper;

    private final BaseQueryWrapperFactory<CustomOfferExtraField> queryFactory = new BaseQueryWrapperFactory<>();


    public CustomOfferExtraField create(CustomOfferExtraField customOfferExtraField) {
        customOfferExtraFieldMapper.insert(customOfferExtraField);
        return customOfferExtraField;
    }

    public List<CustomOfferExtraField> retrieveCustomOfferExtraFields(Long customOfferId) {
        QueryWrapper<CustomOfferExtraField> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("custom_offer_id", customOfferId);
        return customOfferExtraFieldMapper.selectList(queryWrapper);
    }

    public List<CustomOfferExtraField> retrieveCustomOfferExtraFields(List<Long> customOfferIds) {
        QueryWrapper<CustomOfferExtraField> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("custom_offer_id", customOfferIds);
        return customOfferExtraFieldMapper.selectList(queryWrapper);
    }

    public Boolean updateFieldValue(Long customOfferId, String fieldKey, String fieldValue) {
        QueryWrapper<CustomOfferExtraField> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("custom_offer_id", customOfferId);
        queryWrapper.eq("field_key", fieldKey);
        CustomOfferExtraField customOfferExtraField = new CustomOfferExtraField();
        customOfferExtraField.setFieldValue(fieldValue);
        return customOfferExtraFieldMapper.update(customOfferExtraField, queryWrapper) > 0;
    }
}
