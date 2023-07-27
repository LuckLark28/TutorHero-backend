package com.seahigh.tutorheroes.order.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.order.DTO.CustomOfferDTO;
import com.seahigh.tutorheroes.order.DTO.CustomOfferExtraFieldsDTO;
import com.seahigh.tutorheroes.order.VO.CustomOfferVO;
import com.seahigh.tutorheroes.order.access.customOffer.CustomOfferAccess;
import com.seahigh.tutorheroes.order.access.customOffer.CustomOfferExtraFieldAccess;
import com.seahigh.tutorheroes.order.access.OrderAccess;
import com.seahigh.tutorheroes.order.access.demand.DemandAccess;
import com.seahigh.tutorheroes.order.constant.CustomOfferStatusEnum;
import com.seahigh.tutorheroes.order.model.customeOffer.CustomOffer;
import com.seahigh.tutorheroes.order.model.customeOffer.CustomOfferExtraField;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.task.TaskEnum;
import com.seahigh.tutorheroes.order.util.CustomOfferBeanUtil;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.business.feign.EmailFeignClient;
import com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum;
import com.seahigh.tutorheroes.remote.order.model.Demand;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.constant.BusinessTypeConstant;
import com.seahigh.tutorheroes.remote.service.feign.ServiceGoodsFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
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
    @Resource
    private CustomOfferBeanUtil customOfferBeanUtil;
    @Resource
    private ServiceGoodsFeignClient serviceGoodsFeignClient;
    @Resource
    private DemandAccess demandAccess;
    @Resource
    private EmailFeignClient emailFeignClient;

    @Transactional(rollbackFor = Exception.class)
    public CustomOfferVO create(CustomOfferDTO customOfferDTO) {
        log.info("CustomOfferService.create: 入参 {}", customOfferDTO);
        // 新建 CustomerOffer 记录
        CustomOffer customOffer = BeanUtil.copyProperties(customOfferDTO, CustomOffer.class, "businessType");
        customOffer.setBusinessType(BusinessTypeConstant.getValueByName(customOfferDTO.getBusinessType()));
        customOffer.setTutorId(AuthUserContext.get().getId());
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

        if (customOffer.getDemandId() == null) {
            log.info("聊天室报价单: {}, 新增定时任务", customOfferVO);
            // 如果是自定义报价，需要添加延时任务，24小时以后，如果订单没有成交，则自动失效
            RedisUtil.addZSet(TaskEnum.OFFER_TIMEOUT.getKey(), customOffer.getId().toString(), TimeUtils.now() + 60 * 60 * 24);
        } else {
            // demand 的报价发邮件通知
            EmailDTO emailDTO = new EmailDTO();
            emailDTO.setContent(StrUtil.format("{}-{}-{}-{}", customOffer.getTargetUserId(), customOffer.getTutorId(), customOffer.getDemandId(), customOffer.getPrice()));
            emailFeignClient.sendNewBidNotification(emailDTO);
        }

        return customOfferVO;
    }

    public CustomOfferVO update(CustomOfferDTO customOfferDTO) {
        log.info("CustomOfferService.update: 入参 {}", customOfferDTO);
        CustomOffer customOffer = customOfferAccess.retrieveCustomerOffer(customOfferDTO.getId());
        if (customOffer == null) {
            throw new TutorHeroesException("报价不存在");
        } else if (!customOffer.getTutorId().equals(AuthUserContext.get().getId())) {
            throw new TutorHeroesException("你没有权限");
        } else if (!customOffer.getStatus().equals(CustomOfferStatusEnum.VALID.getValue())) {
            throw new TutorHeroesException("报价状态不允许修改！");
        }

        // 更新 CustomerOffer 记录
        customOffer = BeanUtil.copyProperties(customOfferDTO, CustomOffer.class, "businessType");
        customOffer.setBusinessType(BusinessTypeConstant.getValueByName(customOfferDTO.getBusinessType()));
        customOfferAccess.updateCustomOffer(customOffer);
        Long customOfferId = customOffer.getId();

        // 更新 CustomerOfferExtraFields 记录
        List<CustomOfferExtraField> savedCustomOfferExtraFields = customOfferExtraFieldAccess.retrieveCustomOfferExtraFields(customOfferId);
        Map<String, String> fieldValueMap = savedCustomOfferExtraFields.stream().collect(Collectors.toMap(CustomOfferExtraField::getFieldKey, CustomOfferExtraField::getFieldValue));

        List<CustomOfferExtraFieldsDTO> extraFieldsDTOS = customOfferDTO.getExtraFields();
        List<CustomOfferExtraField> customOfferExtraFields = BeanUtil.copyToList(extraFieldsDTOS, CustomOfferExtraField.class);
        for (CustomOfferExtraField customOfferExtraField : customOfferExtraFields) {
            String fieldValue = fieldValueMap.get(customOfferExtraField.getFieldKey());
            if (!Objects.equals(fieldValue, customOfferExtraField.getFieldValue())) {
                log.info("CustomOfferService.update: 字段 {} 更新", customOfferExtraField.getFieldKey());
                customOfferExtraFieldAccess.updateFieldValue(customOfferId, customOfferExtraField.getFieldKey(), customOfferExtraField.getFieldValue());
            }
        }

        CustomOfferVO customOfferVO = BeanUtil.copyProperties(customOffer, CustomOfferVO.class);
        customOfferVO.setBusinessType(BusinessTypeConstant.getNameByValue(customOffer.getBusinessType()));
        Map<String, String> collect = customOfferExtraFields.stream().collect(Collectors.toMap(CustomOfferExtraField::getFieldKey, CustomOfferExtraField::getFieldValue));
        customOfferVO.setExtraFields(collect);
        return customOfferVO;
    }

    public CustomOfferVO getCustomerOffer(Long customOfferId) {
        CustomOffer customOffer = customOfferAccess.retrieveCustomerOffer(customOfferId);
        if (customOffer == null) {
            return null;
        } else if (!customOffer.getTargetUserId().equals(AuthUserContext.get().getId()) && !customOffer.getTutorId().equals(AuthUserContext.get().getId()) && !AuthUserContext.get().getSysType().equals(SystemTypeEnum.PLATFORM.value())) {
            throw new TutorHeroesException("你没有权限");
        }
        CustomOfferVO customOfferVO = BeanUtil.copyProperties(customOffer, CustomOfferVO.class);
        customOfferVO.setBusinessType(BusinessTypeConstant.getNameByValue(customOffer.getBusinessType()));
        customOfferVO.setStatus(Objects.requireNonNull(CustomOfferStatusEnum.getByValue(customOffer.getStatus())).getName());

        List<CustomOfferExtraField> customOfferExtraFields = customOfferExtraFieldAccess.retrieveCustomOfferExtraFields(customOfferId);
        Map<String, String> collect = customOfferExtraFields.stream().collect(Collectors.toMap(CustomOfferExtraField::getFieldKey, CustomOfferExtraField::getFieldValue));
        customOfferVO.setExtraFields(collect);

        return customOfferVO;
    }

    public List<CustomOfferVO> getCustomOfferByDemand(Long demandId) {
        Demand demand = demandAccess.retrieveDemandById(demandId);
        if (!AuthUserContext.get().getSysType().equals(SystemTypeEnum.PLATFORM.value()) && !Objects.equals(demand.getUserId(), AuthUserContext.get().getId())) {
            throw new TutorHeroesException("无权查看该需求的报价");
        }

        List<CustomOffer> customOffers = customOfferAccess.retrieveCustomerOfferByDemandId(demandId);
        if (customOffers.size() == 0) {
            return Collections.emptyList();
        }
        List<Long> customOfferIds = customOffers.stream().map(CustomOffer::getId).collect(Collectors.toList());
        List<CustomOfferExtraField> customOfferExtraFields = customOfferExtraFieldAccess.retrieveCustomOfferExtraFields(customOfferIds);

        List<Long> serviceGoodsIds = customOffers.stream().map(CustomOffer::getServiceGoodsId).collect(Collectors.toList());
        List<ServiceGoodsBasicInfoVO> serviceBasicInfos = serviceGoodsFeignClient.getServiceBasicInfos(serviceGoodsIds, false, true, true).getData();

        return customOfferBeanUtil.mapModelToCustomOfferVO(customOffers, customOfferExtraFields, serviceBasicInfos);
    }

    public CustomOfferVO getCustomOfferByDemandAndTutor(Long demandId, Long tutorId) {
        CustomOffer customOffer = customOfferAccess.retrieveCustomerOfferByDemandAndTutor(demandId, tutorId);
        if (customOffer == null) {
            return null;
        }
        log.info(customOffer.toString());
        List<CustomOfferExtraField> customOfferExtraFields = customOfferExtraFieldAccess.retrieveCustomOfferExtraFields(customOffer.getId());

        ServiceGoodsBasicInfoVO serviceBasicInfo = serviceGoodsFeignClient.getServiceBasicInfo(customOffer.getServiceGoodsId(), false, true, true).getData();

        return customOfferBeanUtil.mapModelToCustomOfferVO(customOffer, customOfferExtraFields, serviceBasicInfo);
    }

    public List<CustomOfferVO> getCustomOfferList(List<Long> customOfferIds, Boolean includingExtraFields) {
        List<CustomOffer> customOffers = customOfferAccess.retrieveCustomerOfferList(customOfferIds);
        List<CustomOfferExtraField> customOfferExtraFields = null;
        if (includingExtraFields) {
            customOfferExtraFields = customOfferExtraFieldAccess.retrieveCustomOfferExtraFields(customOfferIds);
        }

        return customOfferBeanUtil.mapModelToCustomOfferVO(customOffers, customOfferExtraFields, null);
    }

    @Transactional(rollbackFor = Exception.class)
    public void offerTimeout(Long offerId) {
        customOfferAccess.updateCustomOfferStatus(offerId, CustomOfferStatusEnum.TIMEOUT);
        Order order = orderAccess.retrieveOrderByOfferId(offerId);
        if (order != null) {
            orderService.updateOrderStatus(order.getId(), OrderStatusEnum.TIMEOUT);
        }
    }

    public PageVO<CustomOfferVO> getCustomOfferByTutor(PageDTO pageDTO, Long tutorId, Integer status) {
        Page<CustomOffer> customOfferPage = customOfferAccess.retrieveCustomOfferPage(pageDTO, tutorId, status);
        List<CustomOffer> customOffers = customOfferPage.getRecords();
        List<CustomOfferVO> customOfferVOList = customOfferBeanUtil.mapModelToCustomOfferVO(customOffers, null, null);

        PageVO<CustomOfferVO> pageVO = new PageVO<>();
        pageVO.setTotal(customOfferPage.getTotal());
        pageVO.setCurrent(customOfferPage.getCurrent());
        pageVO.setList(customOfferVOList);
        return pageVO;
    }

    public CustomOfferVO getAcceptedCustomOfferByDemand(Long demandId) {
        CustomOffer customOffer = customOfferAccess.retrieveAcceptedCustomOffer(demandId);
        if (customOffer == null) {
            return null;
        }
        List<CustomOfferExtraField> customOfferExtraFields = customOfferExtraFieldAccess.retrieveCustomOfferExtraFields(customOffer.getId());
        ServiceGoodsBasicInfoVO serviceBasicInfo = serviceGoodsFeignClient.getServiceBasicInfo(customOffer.getServiceGoodsId(), false, true, true).getData();
        return customOfferBeanUtil.mapModelToCustomOfferVO(customOffer, customOfferExtraFields, serviceBasicInfo);
    }
}
