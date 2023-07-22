package com.seahigh.tutorheroes.university.controller.backstage;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.university.DTO.OrderCaseDTO;
import com.seahigh.tutorheroes.university.DTO.OrderCaseQueryDTO;
import com.seahigh.tutorheroes.university.VO.OrderCaseVO;
import com.seahigh.tutorheroes.university.model.OrderCase;
import com.seahigh.tutorheroes.university.service.OrderCaseService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author wangyonggang
 * @date 2023/7/21
 * @description
 */
@RestController("/backstage/orderCase")
@RequestMapping("/backstage/order-case")
public class OrderCaseController {
    @Resource
    private OrderCaseService orderCaseService;

    @PostMapping
    public ServerResponseEntity<String> newOrderCase(@Valid @RequestBody OrderCaseDTO orderCaseDTO) {
        if (orderCaseDTO.getTutorId() == null) {
            return ServerResponseEntity.showFailMsg("导师不能为空");
        }
        orderCaseService.createNewOrderCase(orderCaseDTO);
        return ServerResponseEntity.success("OK!");
    }

    @GetMapping("/page")
    public ServerResponseEntity<PageVO<OrderCaseVO>> getOrderCases(@Valid PageDTO pageDTO, OrderCaseQueryDTO orderCaseQueryDTO) {
        PageVO<OrderCaseVO> orderCases = orderCaseService.getOrderCaseInPage(pageDTO, orderCaseQueryDTO);
        return ServerResponseEntity.success(orderCases);
    }

    @PutMapping("/verify")
    public ServerResponseEntity<String> verifyOrderCase(@RequestParam Long orderCaseId) {
        orderCaseService.verifyOrderCase(orderCaseId, true);
        return ServerResponseEntity.success("OK!");
    }

    @PutMapping("/reject")
    public ServerResponseEntity<String> rejectOrderCase(@RequestParam Long orderCaseId) {
        orderCaseService.verifyOrderCase(orderCaseId, false);
        return ServerResponseEntity.success("OK!");
    }
}
