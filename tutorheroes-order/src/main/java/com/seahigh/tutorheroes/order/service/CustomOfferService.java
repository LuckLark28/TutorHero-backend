package com.seahigh.tutorheroes.order.service;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.order.DTO.CustomOfferDTO;
import com.seahigh.tutorheroes.order.DTO.CustomOfferExtraFieldsDTO;
import com.seahigh.tutorheroes.order.VO.CustomOfferVO;
import com.seahigh.tutorheroes.order.access.customOffer.CustomOfferAccess;
import com.seahigh.tutorheroes.order.access.customOffer.CustomOfferExtraFieldAccess;
import com.seahigh.tutorheroes.order.access.OrderAccess;
import com.seahigh.tutorheroes.order.constant.CustomOfferStatusEnum;
import com.seahigh.tutorheroes.order.model.customeOffer.CustomOffer;
import com.seahigh.tutorheroes.order.model.customeOffer.CustomOfferExtraField;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.task.TaskEnum;
import com.seahigh.tutorheroes.remote.service.constant.BusinessTypeConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/5/7
 * @description
 */
@Service
@Slf4j
public class CustomOfferService {
    @Resource
    private CustomOfferAccess customOfferAccess;
    @Resource
    private CustomOfferExtraFieldAccess customOfferExtraFieldAccess;
    @Resource
    private OrderService orderService;
    @Resource
    private OrderAccess orderAccess;

    @Transactional
    public ServerResponseEntity<CustomOfferVO> create(CustomOfferDTO customOfferDTO) {
        log.info("CustomOfferService.create: 入参 {}", customOfferDTO);
        // 新建 CustomerOffer 记录
        CustomOffer customOffer = BeanUtil.copyProperties(customOfferDTO, CustomOffer.class, "businessType");
        customOffer.setBusinessType(BusinessTypeConstant.getValueByName(customOfferDTO.getBusinessType()));
        customOffer = customOfferAccess.createNew(customOffer);
        Long customOfferId = customOffer.getId();

        // 新建 CustomerOfferExtraFields 记录
        List<CustomOfferExtraFieldsDTO> extraFieldsDTOS = customOfferDTO.getExtraFields();
        List<CustomOfferExtraField> customOfferExtraFields = BeanUtil.copyToList(extraFieldsDTOS, CustomOfferExtraField.class);
        customOfferExtraFields.forEach(e -> e.setCustomOfferId(customOfferId));
        customOfferExtraFields.forEach(e -> customOfferExtraFieldAccess.create(e));

        CustomOfferVO customOfferVO = BeanUtil.copyProperties(customOffer, CustomOfferVO.class);
        customOfferVO.setBusinessType(BusinessTypeConstant.getNameByValue(customOffer.getBusinessType()));

        Map<String, String> collect = customOfferExtraFields.stream().collect(Collectors.toMap(CustomOfferExtraField::getFieldKey, CustomOfferExtraField::getFieldValue));
        customOfferVO.setExtraFields(collect);

        // 添加延时任务，24小时以后，如果订单没有成交，则自动失效
        RedisUtil.addZSet(TaskEnum.OFFER_TIMEOUT.getKey(), customOffer.getId().toString(), TimeUtils.now() + 60 * 60 * 24);

        return ServerResponseEntity.success(customOfferVO);
    }

    public CustomOfferVO getCustomerOffer(Long customOfferId) {
        CustomOffer customOffer = customOfferAccess.retrieveCustomerOffer(customOfferId);
        if (customOffer == null) {
            return null;
        }
        CustomOfferVO customOfferVO = BeanUtil.copyProperties(customOffer, CustomOfferVO.class);
        customOfferVO.setBusinessType(BusinessTypeConstant.getNameByValue(customOffer.getBusinessType()));
        customOfferVO.setStatus(Objects.requireNonNull(CustomOfferStatusEnum.getByValue(customOffer.getStatus())).getName());

        List<CustomOfferExtraField> customOfferExtraFields = customOfferExtraFieldAccess.retrieveCustomOfferExtraFields(customOfferId);
        Map<String, String> collect = customOfferExtraFields.stream().collect(Collectors.toMap(CustomOfferExtraField::getFieldKey, CustomOfferExtraField::getFieldValue));
        customOfferVO.setExtraFields(collect);

        return customOfferVO;
    }

    public List<CustomOfferVO> getCustomOfferList(List<Long> customOfferIds) {
        return getCustomOfferList(customOfferIds, true);
    }

    public List<CustomOfferVO> getCustomOfferList(List<Long> customOfferIds, Boolean includingExtraFields) {
        List<CustomOffer> customOffers = customOfferAccess.retrieveCustomerOfferList(customOfferIds);
        List<CustomOfferVO> customOfferVOS = new ArrayList<>();
        for (CustomOffer customOffer : customOffers) {
            CustomOfferVO customOfferVO = BeanUtil.copyProperties(customOffer, CustomOfferVO.class);
            customOfferVO.setBusinessType(BusinessTypeConstant.getNameByValue(customOffer.getBusinessType()));
            customOfferVO.setStatus(Objects.requireNonNull(CustomOfferStatusEnum.getByValue(customOffer.getStatus())).getName());
            customOfferVOS.add(customOfferVO);
        }
        if (!includingExtraFields) {
            return customOfferVOS;
        }
        List<CustomOfferExtraField> customOfferExtraFields = customOfferExtraFieldAccess.retrieveCustomOfferExtraFields(customOfferIds);
        Map<Long, List<CustomOfferExtraField>> customOfferIdExtraFieldsMap = customOfferExtraFields.stream().collect(Collectors.groupingBy(CustomOfferExtraField::getCustomOfferId));
        for (CustomOfferVO customOfferVO : customOfferVOS) {
            List<CustomOfferExtraField> customOfferExtraFields1 = customOfferIdExtraFieldsMap.get(Long.valueOf(customOfferVO.getId()));
            customOfferVO.setExtraFields(customOfferExtraFields1.stream().collect(Collectors.toMap(CustomOfferExtraField::getFieldKey, CustomOfferExtraField::getFieldValue)));
        }
        return customOfferVOS;
    }

    @Transactional
    public void offerTimeout(Long offerId) {
        Order order = orderAccess.retrieveOrderByOfferId(offerId);
        orderService.updateOrderTimeout(order.getId());
        customOfferAccess.updateCustomOfferStatus(offerId, CustomOfferStatusEnum.TIMEOUT.getValue());
    }
}
