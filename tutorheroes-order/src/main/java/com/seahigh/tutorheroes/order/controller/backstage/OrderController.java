package com.seahigh.tutorheroes.order.controller.backstage;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.BackstageOrderQueryDTO;
import com.seahigh.tutorheroes.order.VO.OrderVO;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.service.OrderService;
import com.seahigh.tutorheroes.order.util.OrderBeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Collections;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/2
 * @description
 */
@Slf4j
@RestController("BackstageOrderController")
@RequestMapping("/backstage")
public class OrderController {
    @Resource
    private OrderService orderService;
    @Resource
    private OrderBeanUtil orderBeanUtil;

    @GetMapping("/page")
    public ServerResponseEntity<PageVO<OrderVO>> orderPage(@Valid PageDTO pageDTO, BackstageOrderQueryDTO orderQueryDTO) {
        Page<Order> orderPage = orderService.getOrderInPage(pageDTO, orderQueryDTO);
        PageVO<OrderVO> pageVO = new PageVO<>();
        pageVO.setTotal(orderPage.getTotal());
        pageVO.setCurrent(orderPage.getCurrent());

        if (orderPage.getRecords().size() == 0) {
            pageVO.setList(Collections.emptyList());
            return ServerResponseEntity.success(pageVO);
        }

        List<Order> records = orderPage.getRecords();
        List<OrderVO> orderVOS = orderBeanUtil._mapModelToOrderVO(records, false, false, true, true);
        pageVO.setList(orderVOS);
        log.info("请求完成");
        return ServerResponseEntity.success(pageVO);
    }

}
