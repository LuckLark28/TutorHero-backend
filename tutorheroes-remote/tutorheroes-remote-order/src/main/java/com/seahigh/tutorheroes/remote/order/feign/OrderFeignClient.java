package com.seahigh.tutorheroes.remote.order.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.model.Demand;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import static com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX;

/**
 * @author wangyonggang
 * @date 2023/5/18
 * @description
 */
@FeignClient(value = "tutorheroes-order",contextId = "order")
public interface OrderFeignClient {

    @GetMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/order/basic-info")
    ServerResponseEntity<OrderBasicInfoVO> getOrderBasicInfo(@RequestParam(value = "orderId") Long orderId);

    @PutMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/order/order-paid")
    ServerResponseEntity<Void> orderPaid(@RequestParam(value = "orderId") Long orderId);

    @PutMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/order/order-delivered")
    ServerResponseEntity<Void> orderDelivered(@RequestParam(value = "orderId") Long orderId);

    @PutMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/order/need-review")
    ServerResponseEntity<Void> orderNeedReviewed(@RequestParam(value = "orderId") Long orderId);
}
