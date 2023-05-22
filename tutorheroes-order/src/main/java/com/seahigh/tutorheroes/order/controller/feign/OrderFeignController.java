package com.seahigh.tutorheroes.order.controller.feign;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.service.OrderService;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/5/22
 * @description
 */
@RestController
public class OrderFeignController implements OrderFeignClient {
    @Resource
    private OrderService orderService;

    @Override
    public ServerResponseEntity<OrderBasicInfoVO> getOrderBasicInfo(Long orderId) {
        Order order = orderService.getOrder(orderId);
        OrderBasicInfoVO orderVO = BeanUtil.copyProperties(order, OrderBasicInfoVO.class);
        return ServerResponseEntity.success(orderVO);
    }

    @Override
    public ServerResponseEntity<String> orderPaid(Long orderId) {
        return ServerResponseEntity.success(orderService.updateOrderPaid(orderId));
    }
}
