package com.seahigh.tutorheroes.order.controller.web;

import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.OrderRateDTO;
import com.seahigh.tutorheroes.order.VO.OrderRateVO;
import com.seahigh.tutorheroes.order.service.OrderRateService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/5
 * @description
 */
@RestController
@RequestMapping("/rate")
public class OrderRateController {
    @Resource
    private OrderRateService orderRateService;

    @GetMapping("/ua/page")
    public ServerResponseEntity<PageVO<OrderRateVO>> getOrderRatePage(@RequestParam Long serviceGoodsId,
                                                                      @RequestParam Integer page,
                                                                      @RequestParam Integer size) {
        return ServerResponseEntity.success(orderRateService.getServiceRatePage(serviceGoodsId, page, size));
    }

    @GetMapping("/by-order")
    public ServerResponseEntity<List<OrderRateVO>> getRateByOrderId(@RequestParam Long orderId) {
        return orderRateService.getOrderRateByOrderId(orderId);
    }

    @PostMapping
    public ServerResponseEntity<OrderRateVO> createOrderRate(@Valid @RequestBody OrderRateDTO orderRateDTO) {
        return ServerResponseEntity.success(orderRateService.createOrderRate(orderRateDTO, false));
    }
}
