package com.seahigh.tutorheroes.order.controller.web;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.CreateOrderDTO;
import com.seahigh.tutorheroes.order.DTO.OrderQueryDTO;
import com.seahigh.tutorheroes.order.VO.OrderVO;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.service.OrderService;
import com.seahigh.tutorheroes.order.util.OrderBeanUtil;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping
@Slf4j
public class OrderController {
    @Resource
    private OrderService orderService;
    @Resource
    private OrderBeanUtil orderBeanUtil;

    @PostMapping("/by-offer")
    public ServerResponseEntity<OrderVO> createOrderByOffer(@RequestBody CreateOrderDTO createOrderDTO) {
        return ServerResponseEntity.success(orderService.createOrderByOfferId(createOrderDTO));
    }

    @GetMapping("/by-offer")
    public ServerResponseEntity<OrderVO> getOrderByOffer(@RequestParam Long offerId) {
        Order order = orderService.getOrderByOfferId(offerId);
        return ServerResponseEntity.success(orderBeanUtil.mapModelToOrderVO(order, null, null, null, null));
    }

    @GetMapping
    public ServerResponseEntity<OrderVO> getOrder(@RequestParam Long orderId) {
        Order order = orderService.getOrder(orderId);
        if (order == null) {
            return ServerResponseEntity.showFailMsg("订单不存在！");
        }

        OrderVO orderVO = orderBeanUtil._mapModelToOrderVO(order);

        return ServerResponseEntity.success(orderVO);
    }

    @GetMapping("/page-by-user")
    public ServerResponseEntity<PageVO<OrderVO>> getOrderPage(@Valid PageDTO pageDTO, OrderQueryDTO orderQueryDTO, @RequestParam Boolean isTutor) {
        Page<Order> orderPage = orderService.getOrderPageByUserId(pageDTO, orderQueryDTO, isTutor);

        if (orderPage.getRecords().size() == 0) {
            PageVO<OrderVO> orderVOPageVO = new PageVO<>();
            BeanUtil.copyProperties(orderPage, orderVOPageVO);
            orderVOPageVO.setList(Collections.emptyList());
            return ServerResponseEntity.success(orderVOPageVO);
        }
        List<Order> records = orderPage.getRecords();

        List<OrderVO> orderVOS = orderBeanUtil._mapModelToOrderVO(records, !isTutor, isTutor);

        PageVO<OrderVO> orderVOPageVO = new PageVO<>();
        orderVOPageVO.setTotal(orderPage.getTotal());
        orderVOPageVO.setCurrent(orderPage.getCurrent());
        orderVOPageVO.setList(orderVOS);

        return ServerResponseEntity.success(orderVOPageVO);
    }

    @GetMapping("/order-count")
    public ServerResponseEntity<Map<Integer, Long>> getOrderCount(@RequestParam Boolean isTutor) {
        return ServerResponseEntity.success(orderService.getOrderCount(AuthUserContext.get().getId(), isTutor));
    }

    @GetMapping("/order-paid-status")
    public ServerResponseEntity<Boolean> getOrderPaidStatus(@RequestParam Long orderId) {
        return ServerResponseEntity.success(orderService.getOrderPaidStatus(orderId));
    }

    @PutMapping("/close-order")
    public ServerResponseEntity<String> closeOrder(@RequestParam Long orderId) {
        orderService.confirmDeliveredOrder(orderId);
        return ServerResponseEntity.success("OK");
    }

    @GetMapping("/orders-with")
    public ServerResponseEntity<List<OrderVO>> getOrdersWithAsTutor(@RequestParam Long customerId) {
        List<Order> orders = orderService.getOrdersWithAsTutor(customerId);

        List<OrderVO> orderVOS = orderBeanUtil._mapModelToOrderVO(orders, false, true);
        return ServerResponseEntity.success(orderVOS);
    }

    @GetMapping("/progress-order-income")
    public ServerResponseEntity<BigDecimal> getProgressOrderIncome() {
        return ServerResponseEntity.success(orderService.getProgressOrderIncome(AuthUserContext.get().getId()));
    }

    @PutMapping("/cancel-order")
    public ServerResponseEntity<String> cancelOrder(@RequestParam Long orderId) {
        orderService.cancelOrder(orderId);
        return ServerResponseEntity.success("OK");
    }

    @PutMapping("/extend-auto-confirm")
    public ServerResponseEntity<String> extendConfirm(@RequestParam Long orderId) {
        orderService.extendConfirm(orderId);
        return ServerResponseEntity.success("OK");
    }

    @GetMapping("/auto-confirm-time")
    public ServerResponseEntity<Long> getAutoConfirmTime(@RequestParam Long orderId) {
        return ServerResponseEntity.success(orderService.getAutoConfirmTime(orderId));
    }
}
