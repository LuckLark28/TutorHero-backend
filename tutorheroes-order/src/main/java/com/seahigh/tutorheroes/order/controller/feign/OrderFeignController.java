package com.seahigh.tutorheroes.order.controller.feign;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.service.OrderService;
import com.seahigh.tutorheroes.order.task.TaskEnum;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import com.seahigh.tutorheroes.remote.order.model.Demand;
import io.seata.core.context.RootContext;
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
    public OrderBasicInfoVO getOrderBasicInfo(Long orderId) {
        Order order = orderService.getOrder(orderId);
        return BeanUtil.copyProperties(order, OrderBasicInfoVO.class);
    }

    @Override
    public String orderPaid(Long orderId) {
        return orderService.updateOrderPaid(orderId);
    }

    @Override
    public Boolean orderDelivered(Long orderId) {
        RedisUtil.removeZSet(TaskEnum.DELIVERY_CONFIRM.getKey(), orderId.toString());
        // 设置定时任务 3 天以后自动关闭订单
        RedisUtil.addZSet(TaskEnum.DELIVERY_CONFIRM.getKey(), orderId.toString(), TimeUtils.now() + 86400 * 3);
        return orderService.updateOrderStatus(orderId, OrderStatusEnum.DELIVERED);
    }

    @Override
    public Boolean orderConfirmDelivered(Long orderId) {
        RedisUtil.removeZSet(TaskEnum.DELIVERY_CONFIRM.getKey(), orderId.toString());
        return orderService.confirmDeliveredOrder(orderId).isSuccess();
    }

    @Override
    public Boolean orderNeedReviewed(Long orderId) {
        RedisUtil.removeZSet(TaskEnum.DELIVERY_CONFIRM.getKey(), orderId.toString());
        return orderService.updateOrderStatus(orderId, OrderStatusEnum.REVISION);
    }
}
