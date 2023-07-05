package com.seahigh.tutorheroes.order.access.customOffer;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.order.access.mapper.CustomOfferMapper;
import com.seahigh.tutorheroes.order.constant.CustomOfferStatusEnum;
import com.seahigh.tutorheroes.order.model.customeOffer.CustomOffer;
import com.seahigh.tutorheroes.remote.business.feign.RongCloudFeignClient;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/7
 * @description
 */
@Repository
public class CustomOfferAccess {

    @Resource
    private CustomOfferMapper customOfferMapper;
    @Resource
    private RongCloudFeignClient rongCloudFeignClient;

    private final BaseQueryWrapperFactory<CustomOffer> queryWrapperFactory = new BaseQueryWrapperFactory<>();


    public CustomOffer createNew(CustomOffer customOffer) {
        customOfferMapper.insert(customOffer);
        return customOffer;
    }

    public CustomOffer retrieveCustomerOffer(Long customOfferId) {
        return customOfferMapper.selectById(customOfferId);
    }

    public Page<CustomOffer> retrieveCustomOfferPage(PageDTO pageDTO, Long tutorId, Integer status) {
        Page<CustomOffer> customOfferPage = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());
        QueryWrapper<CustomOffer> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("tutor_id", tutorId);
        queryWrapper.eq("status", status);
        queryWrapper.orderByDesc("time_created");
        return customOfferMapper.selectPage(customOfferPage, queryWrapper);
    }

    public CustomOffer retrieveCustomerOfferByDemandAndTutor(Long demandId, Long tutorId) {
        QueryWrapper<CustomOffer> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("demand_id", demandId);
        queryWrapper.eq("tutor_id", tutorId);
        return customOfferMapper.selectOne(queryWrapper);
    }

    public List<CustomOffer> retrieveCustomerOfferList(List<Long> customOfferIds) {
        return customOfferMapper.selectBatchIds(customOfferIds);
    }

    public void updateCustomOfferStatus(Long offerId, CustomOfferStatusEnum status) {
        CustomOffer customOffer = new CustomOffer();
        customOffer.setId(offerId);
        customOffer.setStatus(status.getValue());
        customOfferMapper.updateById(customOffer);
    }

    public void updateCustomOfferStatus(List<Long> offerIds, CustomOfferStatusEnum status) {
        QueryWrapper<CustomOffer> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.in("id", offerIds);
        CustomOffer customOffer = new CustomOffer();
        customOffer.setStatus(status.getValue());
        customOfferMapper.update(customOffer, queryWrapper);
    }

    public List<CustomOffer> retrieveCustomerOfferByDemandId(Long demandId) {
        QueryWrapper<CustomOffer> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("demand_id", demandId);
        return customOfferMapper.selectList(queryWrapper);
    }

    public Boolean updateCustomOffer(CustomOffer customOffer) {
        return customOfferMapper.updateById(customOffer) > 0;
    }

    public CustomOffer retrieveAcceptedCustomOffer(Long demandId) {
        QueryWrapper<CustomOffer> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("demand_id", demandId);
        queryWrapper.eq("status", CustomOfferStatusEnum.ACCEPTED.getValue());
        return customOfferMapper.selectOne(queryWrapper);
    }
}
