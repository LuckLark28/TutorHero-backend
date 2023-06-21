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
import com.seahigh.tutorheroes.order.access.demand.BidAccess;
import com.seahigh.tutorheroes.order.access.demand.DemandAccess;
import com.seahigh.tutorheroes.order.constant.CustomOfferStatusEnum;
import com.seahigh.tutorheroes.order.constant.OrderSourceEnum;
import com.seahigh.tutorheroes.order.constant.demand.BidStatusEnum;
import com.seahigh.tutorheroes.order.model.customeOffer.CustomOffer;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.model.demand.Bid;
import com.seahigh.tutorheroes.order.model.demand.Demand;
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
import java.util.stream.Collectors;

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
    @Resource
    private BidAccess bidAccess;
    @Resource
    private DemandAccess demandAccess;

    public ServerResponseEntity<OrderVO> createOrderByOfferId(Long offerId) {
        Order order = orderAccess.retrieveValidOrder(offerId, OrderSourceEnum.OFFER);
        if (order != null) {
            return ServerResponseEntity.success(BeanUtil.copyProperties(order, OrderVO.class));
        }
        // 获取报价信息
        CustomOffer customOffer = customOfferAccess.retrieveCustomerOffer(offerId);
        // 生成订单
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

    public ServerResponseEntity<OrderVO> createOrderByBidId(Long bidId) {
        Order order = orderAccess.retrieveValidOrder(bidId, OrderSourceEnum.BID);
        if (order != null) {
            return ServerResponseEntity.success(BeanUtil.copyProperties(order, OrderVO.class));
        }
        // 获取竞价信息
        Bid bid = bidAccess.retrieveBidById(bidId);
        Demand demand = demandAccess.retrieveDemandById(bid.getDemandId());
        // 生成订单
        Order orderToSave = new Order();
        orderToSave.setBidId(bidId);
        orderToSave.setCustomerId(demand.getUserId());
        orderToSave.setServiceGoodsId(bid.getServiceGoodsId());
        orderToSave.setTimeToDeliver(bid.getDeliveryDate());
        orderToSave.setPrice(bid.getBiddingPrice());
        orderToSave.setServiceFee(_calculateServiceFee(bid.getBiddingPrice()));
        orderToSave.setTutorId(bid.getTutorId());
        log.info("createOrderByBidId 真实保存对象: {}", orderToSave);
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
            // TODO 报警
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
        } else if (order.getBidId() != null) {
            // 需要拿到这个 demand 的其他所有 bid，更新他们的状态
            Bid bid = bidAccess.retrieveBidById(order.getBidId());
            Demand demand = demandAccess.retrieveDemandById(bid.getDemandId());
            List<Bid> bids = bidAccess.retrieveBidsByDemandId(demand.getId());
            List<Long> bidIdsToBeDeclined = bids.stream().map(Bid::getId).filter(id -> !Objects.equals(id, order.getBidId())).collect(Collectors.toList());
            bidAccess.updateBidStatus(bidIdsToBeDeclined, BidStatusEnum.FAILED.getValue());
            // 需要拿到这些 bid 生成的订单，避免有某些订单处于 未支付状态，进而重复支付的情况
            List<Order> orders = orderAccess.retrieveOrderByBidIds(bidIdsToBeDeclined);
            if (orders.size() > 0) {
                List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());
                orderAccess.updateOrderVoidStatus(orderIds);
            }
            // 最后更新中标的 bid 的状态
            bidAccess.updateBidStatus(order.getBidId(), BidStatusEnum.ACCEPTED.getValue());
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
