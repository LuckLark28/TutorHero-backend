package com.seahigh.tutorheroes.university.controller.web;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.service.constant.BusinessTypeConstant;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.university.DTO.OrderCaseDTO;
import com.seahigh.tutorheroes.university.DTO.OrderCaseQueryDTO;
import com.seahigh.tutorheroes.university.VO.OrderCaseVO;
import com.seahigh.tutorheroes.university.constant.OrderCaseStatusEnum;
import com.seahigh.tutorheroes.university.service.OrderCaseService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/7/21
 * @description
 */
@RestController
@RequestMapping("/order-case")
public class OrderCaseController {

    @Resource
    private OrderCaseService orderCaseService;

    @PostMapping
    public ServerResponseEntity<String> newOrderCase(@Valid @RequestBody OrderCaseDTO orderCaseDTO) {
        orderCaseDTO.setTutorId(AuthUserContext.get().getId());
        orderCaseService.createNewOrderCase(orderCaseDTO);
        return ServerResponseEntity.success("OK!");
    }

    @GetMapping("/self")
    public ServerResponseEntity<PageVO<OrderCaseVO>> getSelfOrderCases(@Valid PageDTO pageDTO, OrderCaseQueryDTO orderCaseQueryDTO) {
        orderCaseQueryDTO.setTutorId(AuthUserContext.get().getId());
        PageVO<OrderCaseVO> orderCases = orderCaseService.getOrderCaseInPage(pageDTO, orderCaseQueryDTO);
        return ServerResponseEntity.success(orderCases);
    }

    @GetMapping("/by-tutorId")
    public ServerResponseEntity<List<OrderCaseVO>> getVerifiedOrderCasesByTutorId(@RequestParam Long tutorId, @RequestParam String businessType) {
        Integer businessTypeValue = BusinessTypeConstant.getValueByName(businessType);
        List<OrderCaseVO> orderCases = orderCaseService.getOrderCasesByTutorId(tutorId, businessTypeValue);
        return ServerResponseEntity.success(orderCases);
    }

    @PutMapping
    public ServerResponseEntity<String> updateOrderCase(@Valid @RequestBody OrderCaseDTO orderCaseDTO) {
        if (orderCaseDTO.getId() == null) {
            return ServerResponseEntity.showFailMsg("订单ID不能为空");
        }

        orderCaseService.updateOrderCase(orderCaseDTO);
        return ServerResponseEntity.success("OK!");
    }

    @DeleteMapping
    public ServerResponseEntity<String> deleteOrderCase(@RequestParam Long id) {
        orderCaseService.deleteOrderCase(id);
        return ServerResponseEntity.success("OK!");
    }
}
