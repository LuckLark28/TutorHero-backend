package com.seahigh.tutorheroes.order.service.demand;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.cache.constant.CacheNames;
import com.seahigh.tutorheroes.common.cache.constant.order.DemandCacheNames;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.order.DTO.demand.DemandDTO;
import com.seahigh.tutorheroes.order.DTO.demand.DemandQueryDTO;
import com.seahigh.tutorheroes.order.VO.demand.DemandVO;
import com.seahigh.tutorheroes.order.access.OrderAccess;
import com.seahigh.tutorheroes.order.access.customOffer.CustomOfferAccess;
import com.seahigh.tutorheroes.order.access.demand.DemandAccess;
import com.seahigh.tutorheroes.order.constant.CustomOfferStatusEnum;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.model.customeOffer.CustomOffer;
import com.seahigh.tutorheroes.order.task.TaskEnum;
import com.seahigh.tutorheroes.order.util.DemandBeanUtil;
import com.seahigh.tutorheroes.remote.order.constant.DemandStatusEnum;
import com.seahigh.tutorheroes.remote.order.model.Demand;
import com.seahigh.tutorheroes.remote.service.constant.BusinessTypeConstant;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DemandService {
    @Resource
    private DemandAccess demandAccess;
    @Resource
    private DemandBeanUtil demandBeanUtil;
    @Resource
    private CustomOfferAccess customOfferAccess;
    @Resource
    private OrderAccess orderAccess;

    public ServerResponseEntity<String> createDemand(DemandDTO demandDTO) {
        // 每天最多发布两次需求，否则需要额外收费
        String cacheKey = DemandCacheNames.DEMAND_LIMIT + CacheNames.UNION + AuthUserContext.get().getId();
        Integer demandLimit = RedisUtil.get(cacheKey);
        if (demandLimit == null) {
            demandLimit = 2;
        }

        Demand demand = BeanUtil.copyProperties(demandDTO, Demand.class, "businessType");
        demand.setFileUrl(String.join(",", demandDTO.getFileUrl()));
        demand.setBusinessType(BusinessTypeConstant.getValueByName(demandDTO.getBusinessType()));
        demand.setUserId(AuthUserContext.get().getId());
        if (demandLimit <= 0) {
            demand.setStatus(DemandStatusEnum.WAIT_PAY.getValue());
        }
        demandAccess.insertDemand(demand);

        // 需求的失效时间为 7 天
        if (demand.getStatus().equals(DemandStatusEnum.WAIT_BIDDING.getValue())) {
            RedisUtil.addZSet(TaskEnum.DEMAND_TIMEOUT.getKey(), demand.getId().toString(), TimeUtils.now() + 86400 * 7);
            // 减少一次发布的机会
            RedisUtil.set(cacheKey, demandLimit - 1, DateUtil.endOfDay(new Date()).getTime());
            return ServerResponseEntity.success(demand.getId().toString());
        } else {
            return ServerResponseEntity.showFailMsg(demand.getId().toString());
        }
    }

    public Boolean publishDemand(Long demandId) {
        String cacheKey = DemandCacheNames.DEMAND_LIMIT + CacheNames.UNION + AuthUserContext.get().getId();
        Integer demandLimit = RedisUtil.get(cacheKey);
        if (demandLimit == null) {
            demandLimit = 2;
        }
        if (demandLimit <= 0) {
            return false;
        }
        Demand demand = demandAccess.retrieveDemandById(demandId);
        if (demand == null) {
            throw new TutorHeroesException("需求不存在");
        } else if (!demand.getStatus().equals(DemandStatusEnum.WAIT_PAY.getValue())) {
            throw new TutorHeroesException("需求状态异常！");
        }

        demandAccess.updateDemandStatus(demandId, DemandStatusEnum.WAIT_BIDDING);
        // 需求的失效时间为 7 天
        RedisUtil.addZSet(TaskEnum.DEMAND_TIMEOUT.getKey(), String.valueOf(demandId), TimeUtils.now() + 86400 * 7);
        return true;
    }

    public DemandVO getDemand(Long demandId) {
        Demand demand = demandAccess.retrieveDemandById(demandId);
        if (demand == null) {
            throw new TutorHeroesException("需求不存在");
        }
        return demandBeanUtil._mapModelToDemandVO(demand);
    }

    public ServerResponseEntity<PageVO<DemandVO>> getDemandsInPage(PageDTO pageDTO, DemandQueryDTO demandQueryDTO, Integer status) {
        Page<Demand> demandPage = demandAccess.retrieveDemandPage(pageDTO, demandQueryDTO, status);

        PageVO<DemandVO> pageVO = new PageVO<>();
        pageVO.setTotal(demandPage.getTotal());
        pageVO.setCurrent(demandPage.getCurrent());

        List<Demand> demands = demandPage.getRecords();
        pageVO.setList(demandBeanUtil._mapModelToDemandVO(demands));

        return ServerResponseEntity.success(pageVO);
    }

    public ServerResponseEntity<PageVO<DemandVO>> getSelfPublishedDemandInPage(PageDTO pageDTO, Long userId, Integer status) {
        Page<Demand> demandPage = demandAccess.retrievePublishedDemandsByUserId(pageDTO, userId, status);

        PageVO<DemandVO> pageVO = new PageVO<>();
        pageVO.setTotal(demandPage.getTotal());
        pageVO.setCurrent(demandPage.getCurrent());

        List<Demand> demands = demandPage.getRecords();
        pageVO.setList(demandBeanUtil._mapModelToDemandVO(demands));

        return ServerResponseEntity.success(pageVO);
    }

    @Transactional
    public void demandTimeout(Long demandId) {
        demandAccess.updateDemandStatus(demandId, DemandStatusEnum.TIME_OUT);
        // 需求所有的报价失效
        List<CustomOffer> customOffers = customOfferAccess.retrieveCustomerOfferByDemandId(demandId);
        List<Long> offerIds = customOffers.stream().map(CustomOffer::getId).collect(Collectors.toList());
        customOfferAccess.updateCustomOfferStatus(offerIds, CustomOfferStatusEnum.TIMEOUT.getValue());
        // 所有报价产生的订单失效
        List<Order> orders = orderAccess.retrieveOrderByOfferId(offerIds);
        if (!orders.isEmpty()) {
            List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());
            orderAccess.updateOrderStatus(orderIds, CustomOfferStatusEnum.TIMEOUT.getValue());
        }
    }

    public static void main(String[] args) {
        System.out.println();
    }

    public Demand getDemandModel(Long demandId) {
        return demandAccess.retrieveDemandById(demandId);
    }

    public void updateDemandPaid(Long demandId) {
        Demand demand = new Demand();
        demand.setId(demandId);
        demand.setStatus(DemandStatusEnum.WAIT_BIDDING.getValue());
        demandAccess.updateDemandById(demand);
    }
}
