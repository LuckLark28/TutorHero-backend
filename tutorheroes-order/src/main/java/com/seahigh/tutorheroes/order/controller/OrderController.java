package com.seahigh.tutorheroes.order.controller;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.VO.CustomOfferVO;
import com.seahigh.tutorheroes.order.VO.OrderVO;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.service.CustomOfferService;
import com.seahigh.tutorheroes.order.service.OrderService;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.feign.ServiceGoodsFeignClient;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.remote.user.feign.TutorFeignClient;
import com.seahigh.tutorheroes.remote.user.feign.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/order")
@Slf4j
public class OrderController {

    @Resource
    private OrderService orderService;

    @Resource
    private CustomOfferService customOfferService;

    @Resource
    private ServiceGoodsFeignClient serviceGoodsFeignClient;

    @Resource
    private TutorFeignClient tutorFeignClient;

    @Resource
    private UserFeignClient userFeignClient;

    @GetMapping(value="/ping")
    public ServerResponseEntity<String> ping() {
        log.info("ping");
        return ServerResponseEntity.success("order pong");
    }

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

    @GetMapping("/basic-info")
    public ServerResponseEntity<OrderBasicInfoVO> getOrderBasicInfo(@RequestParam Long orderId) {
        Order order = orderService.getOrder(orderId);
        OrderBasicInfoVO orderVO = BeanUtil.copyProperties(order, OrderBasicInfoVO.class);
        return ServerResponseEntity.success(orderVO);
    }

    @GetMapping
    public ServerResponseEntity<OrderVO> getOrder(@RequestParam Long orderId) {
        Order order = orderService.getOrder(orderId);
        OrderVO orderVO = BeanUtil.copyProperties(order, OrderVO.class);
        Long serviceGoodsId = null;
        Long customerId = null;
        if (order == null) {
            return ServerResponseEntity.showFailMsg("order not found");
        }
        // 拿到 customOffer 信息
        if (order.getOfferId() != null) {
            CustomOfferVO customerOffer = customOfferService.getCustomerOffer(order.getOfferId());
            orderVO.setOfferMessage(customerOffer.getDescription());
            serviceGoodsId = Long.valueOf(customerOffer.getServiceGoodsId());
            customerId = Long.valueOf(customerOffer.getTargetUserId());
        } else if (orderVO.getDemandId() != null) {
            throw new TutorHeroesException("not implemented yet");
        }
        // 拿到 service Goods 信息
        if (serviceGoodsId != null) {
            ServerResponseEntity<ServiceGoodsBasicInfoVO> serviceGoodsBasicInfo = serviceGoodsFeignClient.getServiceBasicInfo(serviceGoodsId);
            if (serviceGoodsBasicInfo.isSuccess()) {
                orderVO.setServiceGoods(serviceGoodsBasicInfo.getData());
            }
        }
        // 获得 tutor 信息
        ServerResponseEntity<TutorBasicInfoVO> tutorBasicInfo = tutorFeignClient.getTutorBasicInfo(order.getTutorId());
        if (tutorBasicInfo.isSuccess()) {
            orderVO.setTutorInfo(tutorBasicInfo.getData());
        }
        // 获得 user 信息
        ServerResponseEntity<UserPublicVO> userInfo = userFeignClient.getUserPublicInfoByUserId(customerId);
        if (userInfo.isSuccess()) {
            orderVO.setCustomerInfo(userInfo.getData());
        }

        return ServerResponseEntity.success(orderVO);
    }

    @GetMapping("/order-paid-status")
    public ServerResponseEntity<Boolean> getOrderPaidStatus(@RequestParam Long orderId) {
        return ServerResponseEntity.success(orderService.getOrderPaidStatus(orderId));
    }

    @PostMapping("/order-paid")
    public ServerResponseEntity<String> orderPaid(@RequestParam Long orderId) {
        return ServerResponseEntity.success(orderService.updateOrderPaid(orderId));
    }
}
