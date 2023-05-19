package com.seahigh.tutorheroes.remote.order.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author wangyonggang
 * @date 2023/5/18
 * @description
 */
@FeignClient(value = "tutorheroes-order",contextId = "order")
public interface OrderFeignClient {

    @GetMapping("/order/basic-info")
    ServerResponseEntity<OrderBasicInfoVO> getOrderBasicInfo(@RequestParam(value = "orderId") Long orderId);

    @PostMapping("/order/order-paid")
    ServerResponseEntity<String> orderPaid(@RequestParam(value = "orderId") Long orderId);
}
