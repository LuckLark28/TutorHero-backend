package com.seahigh.tutorheroes.order.util;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.VO.CustomOfferVO;
import com.seahigh.tutorheroes.order.VO.OrderVO;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.service.CustomOfferService;
import com.seahigh.tutorheroes.order.service.OrderService;
import com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.feign.ServiceGoodsFeignClient;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.remote.user.feign.UserFeignClient;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/6/13
 * @description
 */
@Component
public class OrderBeanUtil {
    @Resource
    private CustomOfferService customOfferService;
    @Resource
    private ServiceGoodsFeignClient serviceGoodsFeignClient;
    @Resource
    private UserFeignClient userFeignClient;

    public OrderVO _mapModelToOrderVO(Order order) {
        OrderVO orderVO = BeanUtil.copyProperties(order, OrderVO.class);
        Long serviceGoodsId = null;
        Long customerId = null;
        // 拿到 customOffer 信息
        if (order.getOfferId() != null) {
            CustomOfferVO customerOffer = customOfferService.getCustomerOffer(order.getOfferId());
            orderVO.setOfferMessage(customerOffer.getDescription());
            serviceGoodsId = Long.valueOf(customerOffer.getServiceGoodsId());
            customerId = Long.valueOf(customerOffer.getTargetUserId());
        } else if (orderVO.getDemandId() != null) {
            throw new TutorHeroesException("not implemented yet");
        }
        // 拿到 service Goods 信息
        if (serviceGoodsId != null) {
            ServiceGoodsBasicInfoVO serviceGoodsBasicInfo = serviceGoodsFeignClient.getServiceBasicInfo(serviceGoodsId);
            orderVO.setServiceGoods(serviceGoodsBasicInfo);
        }
        // 获得 tutor 信息
        UserPublicVO tutorBasicInfo = userFeignClient.getUserPublicInfoByUserId(order.getTutorId());
        orderVO.setTutorInfo(tutorBasicInfo);
        // 获得 user 信息
        UserPublicVO userInfo = userFeignClient.getUserPublicInfoByUserId(customerId);
        orderVO.setCustomerInfo(userInfo);

        return orderVO;
    }

    public List<OrderVO> mapModelToOrderVO(List<Order> orders, Boolean includeTutor, Boolean includeCustomer) {
        return mapModelToOrderVO(orders, true, includeTutor, includeCustomer);
    }

    public List<OrderVO> mapModelToOrderVO(List<Order> orders, Boolean includeServiceGoods, Boolean includeTutor, Boolean includeCustomer) {
        if (orders.size() == 0) {
            return Collections.emptyList();
        }
        List<Long> serviceGoodsIds = new ArrayList<>();
        List<Long> customOfferIds = new ArrayList<>();
        List<Long> bidIds = new ArrayList<>();
        List<Long> customerIds = new ArrayList<>();
        List<Long> tutorIds = new ArrayList<>();
        for (Order record : orders) {
            serviceGoodsIds.add(record.getServiceGoodsId());
            customerIds.add(record.getCustomerId());
            tutorIds.add(record.getTutorId());
            if (record.getOfferId() != null) {
                customOfferIds.add(record.getOfferId());
            } else if (record.getBidId() != null) {
                bidIds.add(record.getBidId());
            }
        }

        Map<Long, ServiceGoodsBasicInfoVO> serviceGoodsIdMap = new HashMap<>();
        if (includeServiceGoods) {
            // 获取 ServiceGoods 信息
            List<ServiceGoodsBasicInfoVO> serviceBasicInfos = serviceGoodsFeignClient.getServiceBasicInfos(serviceGoodsIds);
            serviceGoodsIdMap = serviceBasicInfos.stream().collect(Collectors.toMap(ServiceGoodsBasicInfoVO::getId, serviceGoodsBasicInfoVO -> serviceGoodsBasicInfoVO));
        }

        // 获取 customOffer 信息
        List<CustomOfferVO> customOfferList = customOfferService.getCustomOfferList(customOfferIds, false);
        Map<Long, CustomOfferVO> customOfferIdMap = customOfferList.stream().collect(Collectors.toMap(e -> Long.valueOf(e.getId()), customOfferVO -> customOfferVO));

        // TODO 获取 bid 信息

        Map<Long, UserPublicVO> customerIdMap = new HashMap<>();
        Map<Long, UserPublicVO> tutorIdMap = new HashMap<>();

        if (includeCustomer) {
            // 获取 user 信息
            List<UserPublicVO> customerPublicInfos = userFeignClient.getUserPublicInfosByIds(customerIds);
            customerIdMap = customerPublicInfos.stream().collect(Collectors.toMap(UserPublicVO::getId, userPublicVO -> userPublicVO));
        }
        if (includeTutor) {
            // 获取 tutor 信息
            List<UserPublicVO> tutorPublicInfos = userFeignClient.getUserPublicInfosByIds(tutorIds);
            tutorIdMap = tutorPublicInfos.stream().collect(Collectors.toMap(UserPublicVO::getId, userPublicVO -> userPublicVO));
        }

        List<OrderVO> orderVOList = new ArrayList<>();
        for (Order record : orders) {
            OrderVO orderVO = BeanUtil.copyProperties(record, OrderVO.class);
            if (includeServiceGoods) {
                orderVO.setServiceGoods(serviceGoodsIdMap.get(record.getServiceGoodsId()));
            }
            orderVO.setStatus(OrderStatusEnum.getByValue(record.getStatus()).getName());
            if (includeCustomer) {
                orderVO.setCustomerInfo(customerIdMap.get(record.getCustomerId()));
            }
            if (includeTutor) {
                orderVO.setTutorInfo(tutorIdMap.get(record.getTutorId()));
            }
            if (record.getOfferId() != null) {
                CustomOfferVO customOfferVO = customOfferIdMap.get(record.getOfferId());
                orderVO.setOfferMessage(customOfferVO.getDescription());
            } else if (record.getBidId() != null) {
                // TODO
            }
            orderVOList.add(orderVO);
        }

        return orderVOList;
    }
}
