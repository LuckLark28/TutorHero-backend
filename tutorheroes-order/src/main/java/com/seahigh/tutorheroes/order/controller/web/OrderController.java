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
import com.seahigh.tutorheroes.order.constant.OrderStatusEnum;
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
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.User;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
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
        ServerResponseEntity<UserPublicVO> tutorBasicInfo = userFeignClient.getUserPublicInfoByUserId(order.getTutorId());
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

        List<Long> serviceGoodsIds = new ArrayList<>();
        List<Long> customOfferIds = new ArrayList<>();
        List<Long> bidIds = new ArrayList<>();
        List<Long> customerIds = new ArrayList<>();
        List<Long> tutorIds = new ArrayList<>();
        for (Order record : records) {
            serviceGoodsIds.add(record.getServiceGoodsId());
            customerIds.add(record.getCustomerId());
            tutorIds.add(record.getTutorId());
            if (record.getOfferId() != null) {
                customOfferIds.add(record.getOfferId());
            } else if (record.getBidId() != null) {
                bidIds.add(record.getBidId());
            }
        }

        // 获取 ServiceGoods 信息
        ServerResponseEntity<List<ServiceGoodsBasicInfoVO>> serviceBasicInfos = serviceGoodsFeignClient.getServiceBasicInfos(serviceGoodsIds);
        if (!serviceBasicInfos.isSuccess()) {
            // TODO 报警
            throw new TutorHeroesException("service goods not found");
        }
        Map<Long, ServiceGoodsBasicInfoVO> serviceGoodsIdMap = serviceBasicInfos.getData().stream().collect(Collectors.toMap(ServiceGoodsBasicInfoVO::getId, serviceGoodsBasicInfoVO -> serviceGoodsBasicInfoVO));

        // 获取 customOffer 信息
        List<CustomOfferVO> customOfferList = customOfferService.getCustomOfferList(customOfferIds, false);
        Map<Long, CustomOfferVO> customOfferIdMap = customOfferList.stream().collect(Collectors.toMap(e -> Long.valueOf(e.getId()), customOfferVO -> customOfferVO));

        // TODO 获取 bid 信息
        ServerResponseEntity<List<UserPublicVO>> userPublicInfos;
        if (isTutor) {
            // 获取 user 信息
            userPublicInfos = userFeignClient.getUserPublicInfosByIds(customerIds);
        } else {
            // 获取 tutor 信息
            userPublicInfos = userFeignClient.getUserPublicInfosByIds(tutorIds);
        }
        if (!userPublicInfos.isSuccess()) {
            // TODO 报警
            throw new TutorHeroesException("service goods not found");
        }
        Map<Long, UserPublicVO> userIdMap = userPublicInfos.getData().stream().collect(Collectors.toMap(UserPublicVO::getId, userPublicVO -> userPublicVO));

        List<OrderVO> orderVOList = new ArrayList<>();
        for (Order record : records) {
            OrderVO orderVO = BeanUtil.copyProperties(record, OrderVO.class);
            orderVO.setServiceGoods(serviceGoodsIdMap.get(record.getServiceGoodsId()));
            orderVO.setStatus(OrderStatusEnum.getByValue(record.getStatus()).getName());
            if (isTutor) {
                orderVO.setCustomerInfo(userIdMap.get(record.getCustomerId()));
            } else {
                orderVO.setTutorInfo(userIdMap.get(record.getTutorId()));
            }
            if (record.getOfferId() != null) {
                CustomOfferVO customOfferVO = customOfferIdMap.get(record.getOfferId());
                orderVO.setOfferMessage(customOfferVO.getDescription());
            } else if (record.getBidId() != null) {
                // TODO
            }
            orderVOList.add(orderVO);
        }

        PageVO<OrderVO> orderVOPageVO = new PageVO<>();
        BeanUtil.copyProperties(orderPage, orderVOPageVO);
        orderVOPageVO.setList(orderVOList);

        return ServerResponseEntity.success(orderVOPageVO);
    }

    @GetMapping("/order-paid-status")
    public ServerResponseEntity<Boolean> getOrderPaidStatus(@RequestParam Long orderId) {
        return ServerResponseEntity.success(orderService.getOrderPaidStatus(orderId));
    }

    @PutMapping("/close-order")
    public ServerResponseEntity<String> closeOrder(@RequestParam Long orderId) {
        return orderService.closeOrder(orderId);
    }
}
