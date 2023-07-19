package com.seahigh.tutorheroes.order.task;

import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.order.DTO.OrderRateDTO;
import com.seahigh.tutorheroes.order.VO.CustomOfferVO;
import com.seahigh.tutorheroes.order.VO.demand.DemandVO;
import com.seahigh.tutorheroes.order.access.demand.DemandAccess;
import com.seahigh.tutorheroes.order.constant.CustomOfferStatusEnum;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.service.CustomOfferService;
import com.seahigh.tutorheroes.order.service.OrderRateService;
import com.seahigh.tutorheroes.order.service.OrderService;
import com.seahigh.tutorheroes.order.service.demand.DemandService;
import com.seahigh.tutorheroes.remote.order.constant.DemandStatusEnum;
import com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum;
import com.seahigh.tutorheroes.remote.order.model.Demand;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @author wangyonggang
 * @date 2023/5/22
 * @description
 */
@Component
@Slf4j
public class CrontabTask {
    @Resource
    private CustomOfferService customOfferService;
    @Resource
    private OrderRateService orderRateService;
    @Resource
    private OrderService orderService;
    @Resource
    private DemandService demandService;
    @Resource
    private DemandAccess demandAccess;

    @Scheduled(cron = "0 0/10 * * * ?")
    public void task() {
        // TODO 这两个最好开线程去做，否则是同步的
        log.info("offerTimeout start");
        offerTimeout();

        log.info("autoRate start");
        autoRate();
    }

    @Scheduled(cron = "0 0 0/1 * * ?")
    public void task1() {
        log.info("demandTimeout start");
        demandTimeout();

        log.info("order auto confirm");
        autoConfirmDelivery();
    }


    private void offerTimeout() {
        // 获取截止目前的所有超时的报价
        Set<Object> zSet = RedisUtil.popZSet(TaskEnum.OFFER_TIMEOUT.getKey(), 0L, TimeUtils.now());
        log.info("offerTimeout zSet: {}", zSet);
        if (!zSet.isEmpty()) {
            for (Object object : zSet) {
                Long customOfferId = Long.valueOf((String) object);
                CustomOfferVO customerOffer = customOfferService.getCustomerOffer(customOfferId);
                if (CustomOfferStatusEnum.VALID.getName().equals(customerOffer.getStatus())) {
                    customOfferService.offerTimeout(customOfferId);
                }
            }
        }
    }

    private void autoRate() {
        Set<Object> zSet = RedisUtil.popZSet(TaskEnum.AUTO_RATE.getKey(), 0L, TimeUtils.now());
        log.info("autoRate zSet: {}", zSet);
        if (!zSet.isEmpty()) {
            for (Object object : zSet) {
                Long orderId = Long.valueOf((String) object);
                Order order = orderService.getOrder(orderId);
                if (Objects.equals(order.getStatus(), OrderStatusEnum.WAIT_RATE.getValue())) {
                    OrderRateDTO orderRateDTO = new OrderRateDTO();
                    orderRateDTO.setOrderId(orderId);
                    orderRateDTO.setScore(5);
                    orderRateDTO.setBreakdownScore(List.of(new Integer[]{5, 5, 5}));
                    orderRateDTO.setCustomerId(order.getCustomerId());
                    orderRateDTO.setTutorId(order.getTutorId());
                    orderRateDTO.setContent("用户没有按时评价，系统默认好评");
                    orderRateDTO.setServiceGoodsId(order.getServiceGoodsId());
                    orderRateDTO.setImages(Collections.emptyList());
                    orderRateService.createOrderRate(orderRateDTO, true);
                }
            }
        }
    }

    private void demandTimeout() {
        // 获取截止目前的所有超时的需求
        Set<Object> zSet = RedisUtil.popZSet(TaskEnum.DEMAND_TIMEOUT.getKey(), 0L, TimeUtils.now());
        log.info("demandTimeout zSet: {}", zSet);
        if (!zSet.isEmpty()) {
            for (Object object : zSet) {
                Long demandId = Long.valueOf((String) object);
                Demand demand = demandAccess.retrieveDemandById(demandId);
                if (Objects.equals(demand.getStatus(), DemandStatusEnum.WAIT_BIDDING.getValue())) {
                    demandService.demandTimeout(demandId);
                }
            }
        }
    }

    private void autoConfirmDelivery() {
        Set<Object> zSet = RedisUtil.popZSet(TaskEnum.DELIVERY_CONFIRM.getKey(), 0L, TimeUtils.now());
        log.info("auto confirm delivery zSet: {}", zSet);
        if (!zSet.isEmpty()) {
            for (Object object : zSet) {
                Long orderId = Long.valueOf((String) object);
                orderService.confirmDeliveredOrder(orderId);
            }
        }
    }
}
