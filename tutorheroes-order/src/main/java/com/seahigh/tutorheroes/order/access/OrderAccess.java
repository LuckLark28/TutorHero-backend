package com.seahigh.tutorheroes.order.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.database.util.PageUtil;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.order.DTO.BackstageOrderQueryDTO;
import com.seahigh.tutorheroes.order.DTO.OrderQueryDTO;
import com.seahigh.tutorheroes.order.access.mapper.OrderMapper;
import com.seahigh.tutorheroes.order.constant.OrderSourceEnum;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/17
 * @description
 */
@Repository
@Slf4j
public class OrderAccess {
    @Resource
    public OrderMapper orderMapper;

    private final BaseQueryWrapperFactory<Order> queryFactory = new BaseQueryWrapperFactory<>();

    private final PageUtil<Order, OrderQueryDTO> pageUtil = new PageUtil<>();
    private final PageUtil<Order, BackstageOrderQueryDTO> backstageQueryUtil = new PageUtil<>();

    /**
     * 获取已经生成的，未超时订单
     * @param sourceId demandId 或者 offerId
     * @param type 订单来源类型 {@link OrderSourceEnum}
     */
    public Order retrieveValidOrder(Long sourceId, OrderSourceEnum type) {
        QueryWrapper<Order> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.ne("status", OrderStatusEnum.TIMEOUT.getValue());
        if (type == OrderSourceEnum.BID) {
            queryWrapper.eq("bid_id", sourceId);
        } else if (type == OrderSourceEnum.OFFER) {
            queryWrapper.eq("offer_id", sourceId);
        }
        return orderMapper.selectOne(queryWrapper);
    }

    public Order retrieveOrder(Long orderId) {
        return orderMapper.selectById(orderId);
    }

    public List<Order> retrieveDealtOrder(Long customerId, Long tutorId) {
        QueryWrapper<Order> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("customer_id", customerId);
        queryWrapper.eq("tutor_id", tutorId);
        queryWrapper.ne("status", OrderStatusEnum.PENDING_PAYMENT.getValue());
        queryWrapper.orderByDesc("time_to_deliver");
        return orderMapper.selectList(queryWrapper);
    }

    public Order createOrder(Order order) {
        orderMapper.insert(order);
        return order;
    }

    public boolean updateOrderStatus(Long orderId, Integer status) {
        Order order = new Order();
        order.setId(orderId);
        order.setStatus(status);
        if (OrderStatusEnum.WAIT_RATE.getValue().equals(status)) {
            order.setTimeClosed(TimeUtils.now());
        }
        return orderMapper.updateById(order) == 1;
    }

    public boolean updateOrderStatus(List<Long> orderIds, Integer status) {
        Order order = new Order();
        order.setStatus(status);
        if (OrderStatusEnum.WAIT_RATE.getValue().equals(status)) {
            order.setTimeClosed(TimeUtils.now());
        }
        QueryWrapper<Order> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("id", orderIds);
        return orderMapper.update(order, queryWrapper) > 0;
    }

    public void updateOrderVoidStatus(List<Long> orderIds) {
        Order order = new Order();
        order.setStatus(OrderStatusEnum.TIMEOUT.getValue());
        QueryWrapper<Order> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("id", orderIds);
        orderMapper.update(order, queryWrapper);
    }

    public Order retrieveOrderByOfferId(Long offerId) {
        QueryWrapper<Order> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("offer_id", offerId);
        return orderMapper.selectOne(queryWrapper);
    }

    public List<Order> retrieveOrderByOfferId(List<Long> offerIds) {
        QueryWrapper<Order> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("offer_id", offerIds);
        return orderMapper.selectList(queryWrapper);
    }

    public Page<Order> retrieveOrdersInPageByCustomerId(Long userId, PageDTO pageDTO, OrderQueryDTO orderQueryDTO) {
        Page<Order> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());
        QueryWrapper<Order> queryWrapper = pageUtil.retrievePage(pageDTO, orderQueryDTO);
        queryWrapper.orderByAsc("time_to_deliver");
        queryWrapper.eq("customer_id", userId);
        return orderMapper.selectPage(page, queryWrapper);
    }

    public Page<Order> retrieveOrdersInPageByTutorId(Long userId, PageDTO pageDTO, OrderQueryDTO orderQueryDTO) {
        Page<Order> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());
        QueryWrapper<Order> queryWrapper = pageUtil.retrievePage(pageDTO, orderQueryDTO);
        queryWrapper.orderByAsc("time_to_deliver");
        queryWrapper.eq("tutor_id", userId);
        return orderMapper.selectPage(page, queryWrapper);
    }

    public Long retrieveOrderCount(Long userId, Boolean isTutor, OrderStatusEnum statusEnum) {
        QueryWrapper<Order> queryWrapper = queryFactory.getQueryWrapper();
        if (isTutor) {
            queryWrapper.eq("tutor_id", userId);
        } else {
            queryWrapper.eq("customer_id", userId);
        }
        queryWrapper.eq("status", statusEnum.getValue());
        return orderMapper.selectCount(queryWrapper);

    }

    public Page<Order> retrieveOrdersInPage(PageDTO pageDTO, BackstageOrderQueryDTO orderQueryDTO) {
        QueryWrapper<Order> orderQueryWrapper = backstageQueryUtil.retrievePage(pageDTO, orderQueryDTO);
        return orderMapper.selectPage(new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize()), orderQueryWrapper);
    }

    public List<Order> retrieveOrderByBidIds(List<Long> bidIdsToBeDeclined) {
        QueryWrapper<Order> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("bid_id", bidIdsToBeDeclined);
        return orderMapper.selectList(queryWrapper);
    }

    public void deleteOrder(Long id) {
        Order order = new Order();
        order.setTimeDeleted(TimeUtils.now());
        order.setId(id);
        orderMapper.updateById(order);
    }

    public List<Order> retrieveProgressOrdersByTutorId(Long tutorId) {
        QueryWrapper<Order> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("tutor_id", tutorId);
        queryWrapper.in("status", List.of(OrderStatusEnum.IN_PROGRESS.getValue(), OrderStatusEnum.DELIVERED.getValue()));
        return orderMapper.selectList(queryWrapper);
    }
}
