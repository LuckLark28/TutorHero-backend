package com.seahigh.tutorheroes.order.util;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.order.VO.CustomOfferVO;
import com.seahigh.tutorheroes.order.constant.CustomOfferStatusEnum;
import com.seahigh.tutorheroes.order.model.customeOffer.CustomOffer;
import com.seahigh.tutorheroes.order.model.customeOffer.CustomOfferExtraField;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.constant.BusinessTypeConstant;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/6/24
 * @description
 */
@Component
public class CustomOfferBeanUtil {
    public List<CustomOfferVO> mapModelToCustomOfferVO(List<CustomOffer> customOffers, List<CustomOfferExtraField> customOfferExtraFields, List<ServiceGoodsBasicInfoVO> serviceGoodsBasicInfoVOList) {
        List<CustomOfferVO> customOfferVOS = new ArrayList<>();
        Map<Long, List<CustomOfferExtraField>> customOfferIdExtraFieldsMap = new HashMap<>();
        if (customOfferExtraFields != null) {
            customOfferIdExtraFieldsMap = customOfferExtraFields.stream().collect(Collectors.groupingBy(CustomOfferExtraField::getCustomOfferId));
        }
        Map<Long, ServiceGoodsBasicInfoVO> serviceGoodsBasicInfoVOMap = new HashMap<>();
        if (serviceGoodsBasicInfoVOList != null) {
            serviceGoodsBasicInfoVOMap = serviceGoodsBasicInfoVOList.stream().collect(Collectors.toMap(ServiceGoodsBasicInfoVO::getId, serviceGoodsBasicInfoVO -> serviceGoodsBasicInfoVO));
        }
        for (CustomOffer customOffer : customOffers) {
            CustomOfferVO customOfferVO = BeanUtil.copyProperties(customOffer, CustomOfferVO.class);
            customOfferVO.setBusinessType(BusinessTypeConstant.getNameByValue(customOffer.getBusinessType()));
            customOfferVO.setStatus(Objects.requireNonNull(CustomOfferStatusEnum.getByValue(customOffer.getStatus())).getName());
            if (customOfferExtraFields != null) {
                List<CustomOfferExtraField> customOfferExtraFields1 = customOfferIdExtraFieldsMap.get(Long.valueOf(customOfferVO.getId()));
                customOfferVO.setExtraFields(customOfferExtraFields1.stream().collect(Collectors.toMap(CustomOfferExtraField::getFieldKey, CustomOfferExtraField::getFieldValue)));
            }
            if (serviceGoodsBasicInfoVOList != null) {
                customOfferVO.setServiceGoodsBasicInfo(serviceGoodsBasicInfoVOMap.get(customOffer.getServiceGoodsId()));
            }
            customOfferVOS.add(customOfferVO);
        }
        return customOfferVOS;
    }

    public CustomOfferVO mapModelToCustomOfferVO(CustomOffer customOffer, List<CustomOfferExtraField> customOfferExtraFields, ServiceGoodsBasicInfoVO serviceGoodsBasicInfoVO) {
        CustomOfferVO customOfferVO = BeanUtil.copyProperties(customOffer, CustomOfferVO.class);
        customOfferVO.setBusinessType(BusinessTypeConstant.getNameByValue(customOffer.getBusinessType()));
        customOfferVO.setStatus(Objects.requireNonNull(CustomOfferStatusEnum.getByValue(customOffer.getStatus())).getName());
        if (customOfferExtraFields != null) {
            customOfferVO.setExtraFields(customOfferExtraFields.stream().collect(Collectors.toMap(CustomOfferExtraField::getFieldKey, CustomOfferExtraField::getFieldValue)));
        }
        if (serviceGoodsBasicInfoVO != null) {
            customOfferVO.setServiceGoodsBasicInfo(serviceGoodsBasicInfoVO);
        }
        return customOfferVO;
    }
}
