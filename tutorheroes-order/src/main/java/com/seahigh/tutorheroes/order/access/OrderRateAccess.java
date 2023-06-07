package com.seahigh.tutorheroes.order.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.order.access.mapper.OrderRateMapper;
import com.seahigh.tutorheroes.order.model.OrderRate;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/5
 * @description
 */
@Repository
public class OrderRateAccess {

    @Resource
    private OrderRateMapper orderRateMapper;

    private final BaseQueryWrapperFactory<OrderRate> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    public OrderRate createNew(OrderRate orderRate) {
        orderRateMapper.insert(orderRate);
        return orderRate;
    }

    public Page<OrderRate> retrieveOrderRatesByServiceGoodsId(Long serviceGoodsId, Integer pageNum, Integer pageSize) {
        Page<OrderRate> page = new Page<>(pageNum, pageSize);
        QueryWrapper<OrderRate> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("service_goods_id", serviceGoodsId);
        queryWrapper.orderByDesc("time_created");
        return orderRateMapper.selectPage(page, queryWrapper);
    }

    public List<OrderRate> retrieveOrderRatesByOrderId(Long orderId) {
        QueryWrapper<OrderRate> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("order_id", orderId);
        return orderRateMapper.selectList(queryWrapper);
    }

    public Boolean updateById(OrderRate orderRate) {
        return orderRateMapper.updateById(orderRate) > 0;
    }
}
