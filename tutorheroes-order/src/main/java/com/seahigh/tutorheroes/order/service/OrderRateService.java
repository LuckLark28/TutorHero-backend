package com.seahigh.tutorheroes.order.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.OrderRateDTO;
import com.seahigh.tutorheroes.order.VO.OrderRateVO;
import com.seahigh.tutorheroes.order.access.OrderAccess;
import com.seahigh.tutorheroes.order.access.OrderRateAccess;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.model.OrderRate;
import com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum;
import com.seahigh.tutorheroes.remote.service.DTO.ServiceRateStatisticsDTO;
import com.seahigh.tutorheroes.remote.service.feign.ServiceGoodsFeignClient;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.remote.user.feign.UserFeignClient;
import io.seata.common.util.StringUtils;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author wangyonggang
 * @date 2023/6/5
 * @description
 */
@Service
@Slf4j
public class OrderRateService {
    @Resource
    private OrderRateAccess orderRateAccess;
    @Resource
    private OrderAccess orderAccess;
    @Resource
    private UserFeignClient userFeignClient;
    @Resource
    private ServiceGoodsFeignClient serviceGoodsFeignClient;

    public ServerResponseEntity<PageVO<OrderRateVO>> getOrderRatePage(Long serviceGoodsId, Integer page, Integer size) {
        Page<OrderRate> orderRatePage = orderRateAccess.retrieveOrderRatesByServiceGoodsId(serviceGoodsId, page, size);
        PageVO<OrderRateVO> pageVO = new PageVO<>();
        BeanUtil.copyProperties(orderRatePage, pageVO);
        if (pageVO.getTotal() == 0) {
            pageVO.setList(Collections.emptyList());
            return ServerResponseEntity.success(pageVO);
        }

        List<OrderRate> records = orderRatePage.getRecords();

        List<OrderRateVO> orderRateVOList = _mapOrderRateToVO(records);

        // 获取 UserBasicInfo
        List<Long> userIdList = records.stream().map(OrderRate::getCustomerId).collect(Collectors.toList());
        List<UserPublicVO> userPublicInfos = userFeignClient.getUserPublicInfosByIds(userIdList);
        Map<Long, UserPublicVO> userIdPublicInfoMap = userPublicInfos.stream().collect(Collectors.toMap(UserPublicVO::getId, userPublicVO -> userPublicVO));
        for (OrderRateVO orderRateVO : orderRateVOList) {
            orderRateVO.setCustomerInfo(userIdPublicInfoMap.get(orderRateVO.getCustomerId()));
        }

        Map<Long, List<OrderRateVO>> collect = orderRateVOList.stream().collect(Collectors.groupingBy(OrderRateVO::getReplyTo, Collectors.toList()));
        for (OrderRateVO orderRateVO : collect.get(0L)) {
            orderRateVO.setReplyList(collect.get(Long.valueOf(orderRateVO.getId())));
        }

        pageVO.setList(orderRateVOList);
        return ServerResponseEntity.success(pageVO);
    }

    public ServerResponseEntity<OrderRateVO> getOrderRateByOrderId(Long orderId) {
        OrderRate orderRate = orderRateAccess.retrieveOrderRatesByOrderId(orderId);
        if (orderRate == null) {
            return ServerResponseEntity.success();
        }
        return ServerResponseEntity.success(_mapOrderRateToVO(orderRate));
    }

    @GlobalTransactional
    public ServerResponseEntity<OrderRateVO> createOrderRate(OrderRateDTO orderRateDTO, Boolean isAuto) {
        OrderRate orderRate = BeanUtil.copyProperties(orderRateDTO, OrderRate.class);
        List<Integer> breakdownScore = orderRateDTO.getBreakdownScore();
        orderRate.setBreakdownScore(breakdownScore.stream().map(String::valueOf).collect(Collectors.joining(",")));
        orderRate.setImages(String.join(",", orderRateDTO.getImages()));
        orderRate.setRateType(isAuto ? 0 : 1);
        OrderRate savedOrderRate = orderRateAccess.createNew(orderRate);

        // 修改订单状态
        Order order = orderAccess.retrieveOrder(orderRateDTO.getOrderId());
        if (!Objects.equals(order.getStatus(), OrderStatusEnum.FINISHED.getValue())) {
            orderAccess.updateOrderStatus(orderRateDTO.getOrderId(), OrderStatusEnum.FINISHED.getValue());
        }

        // 修改服务评分统计
        ServiceRateStatisticsDTO serviceRateStatisticsDTO = new ServiceRateStatisticsDTO();
        serviceRateStatisticsDTO.setId(order.getServiceGoodsId());
        serviceRateStatisticsDTO.setRateStar(orderRateDTO.getScore());
        serviceRateStatisticsDTO.setBreakdown1Star(breakdownScore.get(0));
        serviceRateStatisticsDTO.setBreakdown2Star(breakdownScore.get(1));
        serviceRateStatisticsDTO.setBreakdown3Star(breakdownScore.get(2));
        if (!serviceGoodsFeignClient.updateServiceStatistics(serviceRateStatisticsDTO)) {
            throw new RuntimeException("修改服务评分统计失败");
        }
        return ServerResponseEntity.success(_mapOrderRateToVO(savedOrderRate));
    }

    private OrderRateVO _mapOrderRateToVO(OrderRate orderRate) {
        OrderRateVO orderRateVO = BeanUtil.copyProperties(orderRate, OrderRateVO.class);
        String[] split = orderRate.getBreakdownScore().split(",");
        List<String> images = Stream.of(orderRate.getImages().split(",")).filter(StringUtils::isNotBlank).collect(Collectors.toList());
        List<Integer> breakdownScore = new ArrayList<>();
        for (String s : split) {
            breakdownScore.add(Integer.parseInt(s));
        }
        orderRateVO.setBreakdownScore(breakdownScore);
        orderRateVO.setImages(images);
        return orderRateVO;
    }

    private List<OrderRateVO> _mapOrderRateToVO(List<OrderRate> orderRateList) {
        List<OrderRateVO> orderRateVOList = new ArrayList<>();
        for (OrderRate orderRate : orderRateList) {
            OrderRateVO orderRateVO = _mapOrderRateToVO(orderRate);
            orderRateVOList.add(orderRateVO);
        }
        return orderRateVOList;
    }
}
