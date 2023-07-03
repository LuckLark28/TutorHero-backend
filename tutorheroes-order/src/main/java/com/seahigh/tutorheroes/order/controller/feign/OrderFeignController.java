package com.seahigh.tutorheroes.order.controller.feign;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.service.OrderService;
import com.seahigh.tutorheroes.order.task.TaskEnum;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/6/2
 * @description
 */
@RestController
@Slf4j
public class OrderFeignController implements OrderFeignClient {
    @Resource
    private OrderService orderService;

    @Override
    public ServerResponseEntity<OrderBasicInfoVO> getOrderBasicInfo(Long orderId) {
        Order order = orderService.getOrder(orderId);
        return ServerResponseEntity.success(BeanUtil.copyProperties(order, OrderBasicInfoVO.class));
    }

    @Override
    public ServerResponseEntity<Void> orderPaid(Long orderId) {
        orderService.updateOrderPaid(orderId);
        return ServerResponseEntity.success();
    }

    @Override
    public ServerResponseEntity<Void> orderDelivered(Long orderId) {
        RedisUtil.removeZSet(TaskEnum.DELIVERY_CONFIRM.getKey(), orderId.toString());
        // 设置定时任务 3 天以后自动关闭订单
        RedisUtil.addZSet(TaskEnum.DELIVERY_CONFIRM.getKey(), orderId.toString(), TimeUtils.now() + 86400 * 3);
        orderService.updateOrderStatus(orderId, OrderStatusEnum.DELIVERED);
        return ServerResponseEntity.success();
    }

    @Override
    public ServerResponseEntity<Void> orderNeedReviewed(Long orderId) {
        RedisUtil.removeZSet(TaskEnum.DELIVERY_CONFIRM.getKey(), orderId.toString());
        orderService.updateOrderStatus(orderId, OrderStatusEnum.REVISION);
        return ServerResponseEntity.success();
    }
}
