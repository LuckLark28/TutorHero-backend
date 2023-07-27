package com.seahigh.tutorheroes.order.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.order.DTO.BackstageOrderQueryDTO;
import com.seahigh.tutorheroes.order.DTO.CreateOrderDTO;
import com.seahigh.tutorheroes.order.DTO.OrderQueryDTO;
import com.seahigh.tutorheroes.order.VO.OrderVO;
import com.seahigh.tutorheroes.order.access.customOffer.CustomOfferAccess;
import com.seahigh.tutorheroes.order.access.OrderAccess;
import com.seahigh.tutorheroes.order.access.demand.DemandAccess;
import com.seahigh.tutorheroes.order.constant.CustomOfferStatusEnum;
import com.seahigh.tutorheroes.order.constant.OrderSourceEnum;
import com.seahigh.tutorheroes.order.model.customeOffer.CustomOffer;
import com.seahigh.tutorheroes.order.model.Order;
import com.seahigh.tutorheroes.order.task.TaskEnum;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.business.feign.EmailFeignClient;
import com.seahigh.tutorheroes.remote.business.feign.RongCloudFeignClient;
import com.seahigh.tutorheroes.remote.order.constant.DemandStatusEnum;
import com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum;
import com.seahigh.tutorheroes.remote.order.model.Demand;
import com.seahigh.tutorheroes.remote.order.util.PriceCalculator;
import com.seahigh.tutorheroes.remote.payment.DTO.coupon.UseCouponDTO;
import com.seahigh.tutorheroes.remote.payment.feign.CouponFeignClient;
import com.seahigh.tutorheroes.remote.payment.feign.WalletFeignClient;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.feign.ServiceGoodsFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/5/17
 * @description
 */
@Service
@Slf4j
public class OrderService {
    @Resource
    private OrderAccess orderAccess;
    @Resource
    private CustomOfferAccess customOfferAccess;
    @Resource
    private ServiceGoodsFeignClient serviceGoodsFeignClient;
    @Resource
    private CouponFeignClient couponFeignClient;
    @Resource
    private WalletFeignClient walletFeignClient;
    @Resource
    private DemandAccess demandAccess;
    @Resource
    private RongCloudFeignClient rongCloudFeignClient;
    @Resource
    private EmailFeignClient emailFeignClient;

    @Transactional(rollbackFor = Exception.class)
    @GlobalTransactional
    public OrderVO createOrderByOfferId(CreateOrderDTO createOrderDTO) {
        Order order = orderAccess.retrieveValidOrder(createOrderDTO.getOfferId(), OrderSourceEnum.OFFER);
        if (order != null) {
            // 让原来的订单删掉，原因：用户可能使用了不同的优惠券，导致价格变化，进而会导致微信或支付宝支付错误，所以需要重新生成订单
            orderAccess.deleteOrder(order.getId());
        }

        // 获取报价信息
        CustomOffer customOffer = customOfferAccess.retrieveCustomerOffer(createOrderDTO.getOfferId());
        // 生成订单
        Order orderToSave = new Order();
        orderToSave.setOfferId(createOrderDTO.getOfferId());
        orderToSave.setCustomerId(customOffer.getTargetUserId());
        orderToSave.setServiceGoodsId(customOffer.getServiceGoodsId());
        orderToSave.setTimeToDeliver(customOffer.getTimeToDeliver());
        // 这个价格是用户和 tutor 成交的价格
        orderToSave.setPrice(customOffer.getPrice());
        // 这个是服务费
        BigDecimal serviceFee = PriceCalculator.calculateServiceFee(customOffer.getPrice());
        orderToSave.setServiceFee(serviceFee);
        // 这个价格是使用券产生优惠的价格
        if (createOrderDTO.getCouponUserMapId() != null) {
            BigDecimal discount = couponFeignClient.getDiscountAmount(customOffer.getPrice(), serviceFee, createOrderDTO.getCouponUserMapId()).getData();
            orderToSave.setDiscountAmount(discount);
        }
        // 获取对应的服务商品信息，进而拿到 tutorId
        ServiceGoodsBasicInfoVO serviceGoodsBasicInfoVO = serviceGoodsFeignClient.getServiceBasicInfo(customOffer.getServiceGoodsId(), false, false, false).getData();
        orderToSave.setTutorId(serviceGoodsBasicInfoVO.getTutorId());
        log.info("createOrderByOfferId 真实保存对象: {}", orderToSave);
        orderAccess.createOrder(orderToSave);

        // 更新券的状态
        if (createOrderDTO.getCouponUserMapId() != null) {
            UseCouponDTO useCouponDTO = new UseCouponDTO();
            useCouponDTO.setOrderId(orderToSave.getId());
            useCouponDTO.setUserCouponId(createOrderDTO.getCouponUserMapId());
            couponFeignClient.preUseCoupon(useCouponDTO);
        }
        return BeanUtil.copyProperties(orderToSave, OrderVO.class);
    }

    public Order getOrder(Long orderId) {
        return orderAccess.retrieveOrder(orderId);
    }

    public Page<Order> getOrderPageByUserId(PageDTO pageDTO, OrderQueryDTO orderQueryDTO, Boolean isTutor) {
        Page<Order> orderPage = orderAccess.retrieveOrdersInPage(AuthUserContext.get().getId(), pageDTO, orderQueryDTO, isTutor);
        if (isTutor) {
            for (Order record : orderPage.getRecords()) {
                record.setServiceFee(null);
            }
        }
        return orderPage;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateOrderPaid(Long orderId) {
        Order order = orderAccess.retrieveOrder(orderId);
        if (order == null) {
            // TODO 报警
            throw new TutorHeroesException("订单不存在");
        }
        orderAccess.updateOrderStatus(orderId, OrderStatusEnum.IN_PROGRESS.getValue());
        CustomOffer customOffer = customOfferAccess.retrieveCustomerOffer(order.getOfferId());
        if (!customOffer.getDemandId().equals(0L)) {
            List<CustomOffer> customOffers = customOfferAccess.retrieveCustomerOfferByDemandId(customOffer.getDemandId());
            List<Long> offerIdsToBeDeclined = customOffers.stream().map(CustomOffer::getId).filter(id -> !Objects.equals(id, order.getOfferId())).collect(Collectors.toList());
            if (!offerIdsToBeDeclined.isEmpty()) {
                // 修改这个需求的所有其他报价为已拒绝
                customOfferAccess.updateCustomOfferStatus(offerIdsToBeDeclined, CustomOfferStatusEnum.DECLINED);
                // 修改这些报价的订单(如果有)为超时失败
                List<Order> orders = orderAccess.retrieveOrderByOfferId(offerIdsToBeDeclined);
                if (!orders.isEmpty()) {
                    List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());
                    orderAccess.updateOrderStatus(orderIds, OrderStatusEnum.TIMEOUT.getValue());
                }
            }

            // 修改 demand 的情况
            Demand demand = new Demand();
            demand.setId(customOffer.getDemandId());
            demand.setStatus(DemandStatusEnum.BID_ACCEPTED.getValue());
            demandAccess.updateDemandById(demand);
        }
        // 更新报价状态, 同时删除 offer 的定时任务
        _updateCustomOfferStatus(order.getOfferId(), CustomOfferStatusEnum.ACCEPTED);
        RedisUtil.removeZSet(TaskEnum.OFFER_TIMEOUT.getKey(), order.getOfferId().toString());
    }

    public void _updateCustomOfferStatus(Long offerId, CustomOfferStatusEnum customOfferStatusEnum) {
        CustomOffer customOffer = customOfferAccess.retrieveCustomerOffer(offerId);
        if (customOffer.getStatus().equals(CustomOfferStatusEnum.ACCEPTED.getValue())) {
            return;
        }
        customOfferAccess.updateCustomOfferStatus(offerId, customOfferStatusEnum);
        if (customOffer.getDemandId().equals(0L)) {
            rongCloudFeignClient.updateCustomOfferExtension(offerId, customOffer.getTutorId(), customOffer.getTargetUserId(), customOfferStatusEnum.getValue());
        }
    }

    public void updateOrderStatus(Long orderId, OrderStatusEnum orderStatusEnum) {
        orderAccess.updateOrderStatus(orderId, orderStatusEnum.getValue());
    }

    public Boolean getOrderPaidStatus(Long orderId) {
        return Objects.equals(orderAccess.retrieveOrder(orderId).getStatus(), OrderStatusEnum.IN_PROGRESS.getValue());
    }

    public Map<Integer, Long> getOrderCount(Long userId, Boolean isTutor) {
        List<OrderStatusEnum> orderStatuses = new ArrayList<>();
        orderStatuses.add(OrderStatusEnum.IN_PROGRESS);
        orderStatuses.add(OrderStatusEnum.DELIVERED);
        orderStatuses.add(OrderStatusEnum.REVISION);
        orderStatuses.add(OrderStatusEnum.WAIT_RATE);
        if (!isTutor) {
            orderStatuses.add(OrderStatusEnum.PENDING_PAYMENT);
        }
        Map<Integer, Long> map = new HashMap<>();
        for (OrderStatusEnum orderStatus : orderStatuses) {
            Long count = orderAccess.retrieveOrderCount(userId, isTutor, orderStatus);
            map.put(orderStatus.getValue(), count);
        }
        return map;
    }

    @GlobalTransactional
    @Transactional(rollbackFor = Exception.class)
    public void confirmDeliveredOrder(Long orderId) {
        Order order = orderAccess.retrieveOrder(orderId);
        if (!OrderStatusEnum.DELIVERED.getValue().equals(order.getStatus())) {
            throw new TutorHeroesException("订单状态异常！");
        }

        orderAccess.updateOrderStatus(orderId, OrderStatusEnum.WAIT_RATE.getValue());

        // 定时任务，14 天后自动评价
        RedisUtil.addZSet(TaskEnum.AUTO_RATE.getKey(), orderId.toString(), TimeUtils.now() + 86400 * 14);

        // 把款打到 tutor 的冷静期余额
        walletFeignClient.addTutorIncomeToWalletCoolingOff(orderId, PriceCalculator.calculateTutorIncome(order.getPrice()), order.getTutorId());

        EmailDTO emailDTO = new EmailDTO();

        emailDTO.setContent(StrUtil.format("{}-{}-{}", order.getTutorId(), order.getId(), PriceCalculator.calculateTutorIncome(order.getPrice())));
        emailFeignClient.sendOrderFinishEmail(emailDTO);
    }

    public List<Order> getOrdersWithAsTutor(Long customerId) {
        return orderAccess.retrieveDealtOrder(customerId, AuthUserContext.get().getId());
    }

    public Page<Order> getOrderInPage(PageDTO pageDTO, BackstageOrderQueryDTO orderQueryDTO) {
        return orderAccess.retrieveOrdersInPage(pageDTO, orderQueryDTO);
    }

    public Order getOrderByOfferId(Long offerId) {
        return orderAccess.retrieveOrderByOfferId(offerId);
    }

    public BigDecimal getProgressOrderIncome(Long tutorId) {
        List<Order> orders = orderAccess.retrieveProgressOrdersByTutorId(tutorId);
        BigDecimal totalIncome = new BigDecimal(0);
        for (Order order : orders) {
            totalIncome = totalIncome.add(PriceCalculator.calculateTutorIncome(order.getPrice()));
        }
        return totalIncome;
    }

    public void extendConfirm(Long orderId) {
        Double currentTs = RedisUtil.getScoreByKeyAndValue(TaskEnum.DELIVERY_CONFIRM.getKey(), orderId.toString());
        RedisUtil.removeZSet(TaskEnum.DELIVERY_CONFIRM.getKey(), orderId.toString());
        // 在原来基础上延长 4 天
        RedisUtil.addZSet(TaskEnum.DELIVERY_CONFIRM.getKey(), orderId.toString(), currentTs.longValue() + 86400 * 4);
    }

    public Long getAutoConfirmTime(Long orderId) {
        Double score = RedisUtil.getScoreByKeyAndValue(TaskEnum.DELIVERY_CONFIRM.getKey(), orderId.toString());
        if (score == null) {
            throw new TutorHeroesException("不需自动确认");
        }
        return score.longValue();
    }

    @GlobalTransactional
    public void cancelOrder(Long orderId) {
        Order order = orderAccess.retrieveOrder(orderId);
        if (order == null) {
            throw new TutorHeroesException("订单不存在！");
        }
        Integer status = order.getStatus();
        if (!OrderStatusEnum.IN_PROGRESS.getValue().equals(status) && !OrderStatusEnum.DELIVERED.getValue().equals(status) && !OrderStatusEnum.REVISION.getValue().equals(status)) {
            throw new TutorHeroesException("订单状态异常, 无法取消！");
        } else if (!order.getTutorId().equals(AuthUserContext.get().getId()) && !SystemTypeEnum.PLATFORM.value().equals(AuthUserContext.get().getSysType())) {
            throw new TutorHeroesException("您无权取消该订单！");
        }

        orderAccess.updateOrderStatus(orderId, OrderStatusEnum.REFUNDED.getValue());
        // 退款到客户的钱包
        BigDecimal priceToRefund = order.getPrice().add(order.getServiceFee()).subtract(order.getDiscountAmount());
        walletFeignClient.addOrderRefund(orderId, priceToRefund, order.getCustomerId());
        // 发送邮件给客户
        EmailDTO emailDTO = new EmailDTO();
        emailDTO.setContent(StrUtil.format("{}-{}-{}", order.getCustomerId(), order.getId(), priceToRefund));
        emailFeignClient.sendOrderCancelEmail(emailDTO);
    }


}
