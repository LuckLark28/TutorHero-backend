package com.seahigh.tutorheroes.order.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.order.DTO.BackstageOrderQueryDTO;
import com.seahigh.tutorheroes.order.DTO.OrderQueryDTO;
import com.seahigh.tutorheroes.order.VO.OrderVO;
import com.seahigh.tutorheroes.order.access.customOffer.CustomOfferAccess;
import com.seahigh.tutorheroes.order.access.OrderAccess;
import com.seahigh.tutorheroes.order.constant.CustomOfferStatusEnum;
import com.seahigh.tutorheroes.order.constant.OrderSourceType;
import com.seahigh.tutorheroes.order.model.customeOffer.CustomOffer;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.task.TaskEnum;
import com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.feign.ServiceGoodsFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * @author wangyonggang
 * @date 2023/5/17
 * @description
 */
@Service
@Slf4j
public class OrderService {
    @Resource
    private OrderAccess orderAccess;
    @Resource
    private CustomOfferAccess customOfferAccess;
    @Resource
    private ServiceGoodsFeignClient serviceGoodsFeignClient;

    public ServerResponseEntity<OrderVO> createOrderByOfferId(Long offerId) {
        Order order = orderAccess.retrieveValidOrder(offerId, OrderSourceType.OFFER);
        if (order != null) {
            return ServerResponseEntity.success(BeanUtil.copyProperties(order, OrderVO.class));
        }
        // 获取报价信息
        CustomOffer customOffer = customOfferAccess.retrieveCustomerOffer(offerId);
        Order orderToSave = new Order();
        orderToSave.setOfferId(offerId);
        orderToSave.setCustomerId(customOffer.getTargetUserId());
        orderToSave.setServiceGoodsId(customOffer.getServiceGoodsId());
        orderToSave.setTimeToDeliver(customOffer.getTimeToDeliver());
        orderToSave.setPrice(customOffer.getPrice());
        orderToSave.setServiceFee(_calculateServiceFee(customOffer.getPrice()));
        // 获取对应的服务商品信息，进而拿到 tutorId
        ServiceGoodsBasicInfoVO serviceGoodsBasicInfoVO = serviceGoodsFeignClient.getServiceBasicInfo(customOffer.getServiceGoodsId());
        orderToSave.setTutorId(Long.valueOf(serviceGoodsBasicInfoVO.getTutorId()));
        log.info("createOrderByOfferId 真实保存对象: {}", orderToSave);
        orderAccess.createOrder(orderToSave);
        return ServerResponseEntity.success(BeanUtil.copyProperties(orderToSave, OrderVO.class));
    }

    public Order getOrder(Long orderId) {
        return orderAccess.retrieveOrder(orderId);
    }

    public Page<Order> getOrderPageByUserId(PageDTO pageDTO, OrderQueryDTO orderQueryDTO, Boolean isTutor) {
        if (isTutor) {
            Page<Order> orderPage = orderAccess.retrieveOrdersInPageByTutorId(AuthUserContext.get().getId(), pageDTO, orderQueryDTO);
            for (Order record : orderPage.getRecords()) {
                record.setServiceFee(null);
            }
            return orderPage;
        } else {
            return orderAccess.retrieveOrdersInPageByCustomerId(AuthUserContext.get().getId(), pageDTO, orderQueryDTO);
        }
    }

    @Transactional
    public String updateOrderPaid(Long orderId) {
        Order order = orderAccess.retrieveOrder(orderId);
        if (order == null) {
            throw new TutorHeroesException("订单不存在");
        }
        boolean updated = orderAccess.updateOrderStatus(orderId, OrderStatusEnum.IN_PROGRESS.getValue());
        if (!updated) {
            // TODO 报警
            return "update order failed";
        }
        // 更新报价状态, 同时删除 offer 的定时任务
        if (order.getOfferId() != null) {
            customOfferAccess.updateCustomOfferStatus(order.getOfferId(), CustomOfferStatusEnum.ACCEPTED.getValue());
            RedisUtil.removeZSet(TaskEnum.OFFER_TIMEOUT.getKey(), order.getOfferId().toString());
        } else {
            // TODO 更新投标的状态
        }
        return "update order paid success";
    }

    public Boolean updateOrderDelivered(Long orderId) {
        return orderAccess.updateOrderStatus(orderId, OrderStatusEnum.DELIVERED.getValue());
    }

    public String updateOrderTimeout(Long orderId) {
        orderAccess.updateOrderStatus(orderId, OrderStatusEnum.TIMEOUT.getValue());
        return "update order timeout success";
    }

    public Boolean getOrderPaidStatus(Long orderId) {
        return Objects.equals(orderAccess.retrieveOrder(orderId).getStatus(), OrderStatusEnum.IN_PROGRESS.getValue());
    }

    public Map<Integer, Long> getOrderCount(Long userId, Boolean isTutor) {
        List<OrderStatusEnum> orderStatuses = new ArrayList<>();
        orderStatuses.add(OrderStatusEnum.IN_PROGRESS);
        orderStatuses.add(OrderStatusEnum.DELIVERED);
        orderStatuses.add(OrderStatusEnum.REVISION);
        orderStatuses.add(OrderStatusEnum.WAIT_RATE);
        if (!isTutor) {
            orderStatuses.add(OrderStatusEnum.PENDING_PAYMENT);
        }
        Map<Integer, Long> map = new HashMap<>();
        for (OrderStatusEnum orderStatus : orderStatuses) {
            Long count = orderAccess.retrieveOrderCount(userId, isTutor, orderStatus);
            map.put(orderStatus.getValue(), count);
        }
        return map;
    }

    @Transactional(rollbackFor = Exception.class)
    public ServerResponseEntity<String> confirmDeliveredOrder(Long orderId) {
        if (orderAccess.updateOrderStatus(orderId, OrderStatusEnum.WAIT_RATE.getValue())) {
            // 定时任务，14 天后自动评价
            RedisUtil.addZSet(TaskEnum.AUTO_RATE.getKey(), orderId.toString(), TimeUtils.now() + 86400 * 14);
            return ServerResponseEntity.success("成功关闭订单！");
        } else {
            return ServerResponseEntity.showFailMsg("关闭订单失败！");
        }
    }

    public List<Order> getOrdersWithAsTutor(Long customerId) {
        return orderAccess.retrieveDealtOrder(customerId, AuthUserContext.get().getId());
    }

    public Page<Order> getOrderInPage(PageDTO pageDTO, BackstageOrderQueryDTO orderQueryDTO) {
        return orderAccess.retrieveOrdersInPage(pageDTO, orderQueryDTO);
    }

    private BigDecimal _calculateServiceFee(BigDecimal price) {
        // 5% 的服务费
        return price.multiply(new BigDecimal(5)).divide(new BigDecimal(100), RoundingMode.CEILING);
    }
}
