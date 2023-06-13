package com.seahigh.tutorheroes.order.controller.web;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.OrderQueryDTO;
import com.seahigh.tutorheroes.order.VO.CustomOfferVO;
import com.seahigh.tutorheroes.order.VO.OrderVO;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.service.CustomOfferService;
import com.seahigh.tutorheroes.order.service.OrderService;
import com.seahigh.tutorheroes.order.util.OrderBeanUtil;
import com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.feign.ServiceGoodsFeignClient;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.remote.user.feign.UserFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.ServletRequest;
import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping
@Slf4j
public class OrderController {
    @Resource
    private OrderService orderService;
    @Resource
    private CustomOfferService customOfferService;
    @Resource
    private ServiceGoodsFeignClient serviceGoodsFeignClient;
    @Resource
    private UserFeignClient userFeignClient;
    @Resource
    private OrderBeanUtil orderBeanUtil;

    @PostMapping
    public ServerResponseEntity<OrderVO> createOrder(@RequestParam(required = false) Long offerId, @RequestParam(required = false) Long demandId) {
        if (offerId != null) {
            return orderService.createOrderByOfferId(offerId);
        } else if (demandId != null){
            return ServerResponseEntity.showFailMsg("not implemented yet");
        } else {
            return ServerResponseEntity.showFailMsg("invalid params");
        }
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

        List<OrderVO> orderVOS = orderBeanUtil.mapModelToOrderVO(records, !isTutor, isTutor);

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
        return orderService.confirmDeliveredOrder(orderId);
    }

    @GetMapping("/orders-with")
    public ServerResponseEntity<List<OrderVO>> getOrdersWithAsTutor(@RequestParam Long customerId) {
        List<Order> orders = orderService.getOrdersWithAsTutor(customerId);

        List<OrderVO> orderVOS = orderBeanUtil.mapModelToOrderVO(orders, false, true);
        return ServerResponseEntity.success(orderVOS);
    }
}
