package com.seahigh.tutorheroes.order.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.OrderRateDTO;
import com.seahigh.tutorheroes.order.VO.OrderRateVO;
import com.seahigh.tutorheroes.order.access.OrderAccess;
import com.seahigh.tutorheroes.order.access.OrderRateAccess;
import com.seahigh.tutorheroes.order.constant.RateTypeEnum;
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
import org.springframework.web.bind.annotation.GetMapping;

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

    public ServerResponseEntity<PageVO<OrderRateVO>> getServiceRatePage(Long serviceGoodsId, Integer page, Integer size) {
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
        log.info(orderRateVOList.toString());

        pageVO.setList(orderRateVOList);
        return ServerResponseEntity.success(pageVO);
    }

    public ServerResponseEntity<List<OrderRateVO>> getOrderRateByOrderId(Long orderId) {
        List<OrderRate> orderRates = orderRateAccess.retrieveOrderRatesByOrderId(orderId);
        if (orderRates.isEmpty()) {
            return ServerResponseEntity.success(Collections.emptyList());
        }
        return ServerResponseEntity.success(_mapOrderRateToVO(orderRates));
    }

    /**
     * 这里处理的逻辑是：
     * 1. 系统默认评价是五星好评
     * 2. 如果是系统默认评价，用户可以 追评，此时需要修改原来的默认好评（而不是新增评论）
     * 3. 如果是用户自己评价，用户不可以追评，此时需要新增评论
     * @param orderRateDTO 评价信息
     * @param isDefault 是否是系统默认评价
     * @return 评价信息
     */
    @GlobalTransactional
    public ServerResponseEntity<OrderRateVO> createOrderRate(OrderRateDTO orderRateDTO, Boolean isDefault) {
        Long orderId = orderRateDTO.getOrderId();
        List<OrderRate> orderRates = orderRateAccess.retrieveOrderRatesByOrderId(orderId);
        OrderRate orderRate;
        if (orderRates.size() != 0) {
            orderRate = orderRates.get(0);
            if (!Objects.equals(orderRate.getRateType(), RateTypeEnum.AUTO.getValue())) {
                return ServerResponseEntity.showFailMsg("订单已评价, 请勿重复评价");
            }
            BeanUtil.copyProperties(orderRateDTO, orderRate);
            orderRate.setRateType(RateTypeEnum.SECOND.getValue());
        } else {
            orderRate = BeanUtil.copyProperties(orderRateDTO, OrderRate.class);
            orderRate.setRateType(isDefault ? RateTypeEnum.AUTO.getValue() : RateTypeEnum.FIRST.getValue());

        }

        List<Integer> breakdownScore = orderRateDTO.getBreakdownScore();
        orderRate.setBreakdownScore(breakdownScore.stream().map(String::valueOf).collect(Collectors.joining(",")));
        orderRate.setImages(String.join(",", orderRateDTO.getImages()));

        OrderRate savedOrderRate;
        if (orderRate.getId() != null) {
            if (orderRateAccess.updateById(orderRate)) {
                throw new RuntimeException("修改订单评价失败");
            }
            savedOrderRate = orderRate;
        } else {
            savedOrderRate = orderRateAccess.createNew(orderRate);
            // 修改订单状态
            orderAccess.updateOrderStatus(orderRateDTO.getOrderId(), OrderStatusEnum.FINISHED.getValue());
        }

        Order order = orderAccess.retrieveOrder(orderRateDTO.getOrderId());

        // 修改服务评分统计
        ServiceRateStatisticsDTO serviceRateStatisticsDTO = new ServiceRateStatisticsDTO();
        serviceRateStatisticsDTO.setId(order.getServiceGoodsId());
        serviceRateStatisticsDTO.setRateStar(orderRateDTO.getScore());
        serviceRateStatisticsDTO.setBreakdown1Star(breakdownScore.get(0));
        serviceRateStatisticsDTO.setBreakdown2Star(breakdownScore.get(1));
        serviceRateStatisticsDTO.setBreakdown3Star(breakdownScore.get(2));
        serviceRateStatisticsDTO.setIsSecond(orderRate.getId() != null);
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
