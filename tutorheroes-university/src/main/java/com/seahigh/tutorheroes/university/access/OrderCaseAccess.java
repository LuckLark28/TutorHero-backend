package com.seahigh.tutorheroes.university.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.database.util.PageUtil;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.university.DTO.OrderCaseQueryDTO;
import com.seahigh.tutorheroes.university.access.mapper.OrderCaseMapper;
import com.seahigh.tutorheroes.university.model.OrderCase;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/7/20
 * @description
 */
@Repository
public class OrderCaseAccess {

    @Resource
    private OrderCaseMapper orderCaseMapper;

    private final BaseQueryWrapperFactory<OrderCase> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    private final PageUtil<OrderCase, OrderCaseQueryDTO> pageUtil = new PageUtil<>();


    public void insert(OrderCase orderCase) {
        orderCaseMapper.insert(orderCase);
    }

    public Page<OrderCase> retrieveOrderCasePage(PageDTO pageDTO, OrderCaseQueryDTO orderCaseQueryDTO) {
        Page<OrderCase> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());

        QueryWrapper<OrderCase> orderCaseQueryWrapper = pageUtil.retrievePage(pageDTO, orderCaseQueryDTO);
        orderCaseQueryWrapper.orderByDesc("time_created");
        return orderCaseMapper.selectPage(page, orderCaseQueryWrapper);
    }

    public List<OrderCase> retrieveOrderCaseList(Long tutorId, Integer status) {
        QueryWrapper<OrderCase> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("tutor_id", tutorId);
        queryWrapper.eq("status", status);
        return orderCaseMapper.selectList(queryWrapper);
    }

    public OrderCase retrieveOrderCase(Long orderCaseId) {
        return orderCaseMapper.selectById(orderCaseId);
    }

    public void updateById(OrderCase orderCase) {
        orderCaseMapper.updateById(orderCase);
    }

    public void deleteById(Long id) {
        OrderCase orderCase = new OrderCase();
        orderCase.setId(id);
        orderCase.setTimeDeleted(TimeUtils.now());
        orderCaseMapper.updateById(orderCase);
    }
}
