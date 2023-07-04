package com.seahigh.tutorheroes.payment.task;

import com.alipay.api.response.AlipayTradeQueryResponse;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.payment.access.wallet.TopUpOrderAccess;
import com.seahigh.tutorheroes.payment.constant.wallet.MagicValue;
import com.seahigh.tutorheroes.payment.constant.wallet.TopUpOrderStatusEnum;
import com.seahigh.tutorheroes.payment.model.wallet.TopUpOrder;
import com.seahigh.tutorheroes.payment.service.payment.AlipayService;
import com.seahigh.tutorheroes.payment.service.payment.WxpayService;
import com.seahigh.tutorheroes.payment.service.wallet.WalletAccountService;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.constant.DemandStatusEnum;
import com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum;
import com.seahigh.tutorheroes.remote.order.feign.DemandFeignClient;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import com.seahigh.tutorheroes.remote.order.model.Demand;
import com.wechat.pay.java.service.payments.model.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Set;

/**
 * @author wangyonggang
 * @date 2023/5/19
 * @description
 */
@Component
@Slf4j
public class Handler {
    @Resource
    private AlipayService alipayService;
    @Resource
    private WxpayService wxpayService;
    @Resource
    private OrderFeignClient orderFeignClient;
    @Resource
    private TopUpOrderAccess topUpOrderAccess;
    @Resource
    private WalletAccountService walletAccountService;
    @Resource
    private DemandFeignClient demandFeignClient;

    // 写一个 crontab 表达式 每 30 秒执行一次
    @Scheduled(cron = "0/10 * * * * ?")
    public void TaskHandler() {
        // TODO 可以做成异步的
        aliPayCheck();
        wechatPayCheck();
    }

    // 写一个 crontab 表达式，每 10 分钟执行一次
    @Scheduled(cron = "0  */10 * * * ?")
    public void Task2Handler() {
        topUpOrderCheck();
    }

    // 写一个 crontab，每 12 小时执行一次
    @Scheduled(cron = "0  0 0/12 * * ?")
    public void Task3Handler() {
        afterCoolingOff();
    }

    private void aliPayCheck() {
        Set<Object> zSet = RedisUtil.popZSet(TaskEnum.ALIPAY_CHECK.getKey(), 0L, TimeUtils.now());
        log.info("alipay zSet: {}", zSet);
        if (!zSet.isEmpty()) {
            for (Object object : zSet) {
                String[] split = ((String) object).split("-");
                int retry = Integer.parseInt(split[0]);
                String outTradeNo = split[1];
                if (outTradeNo.startsWith(MagicValue.TOP_UP_ORDER_PREFIX)) {
                    Long topUpOrderId = Long.valueOf(outTradeNo.replace(MagicValue.TOP_UP_ORDER_PREFIX, ""));
                    TopUpOrder topUpOrder = topUpOrderAccess.retrieveById(topUpOrderId);
                    if (TopUpOrderStatusEnum.WAIT_PAY.getValue().equals(topUpOrder.getStatus())) {
                        AlipayTradeQueryResponse alipayTradeQueryResponse = alipayService.queryOrder(outTradeNo);
                        if (!"TRADE_SUCCESS".equals(alipayTradeQueryResponse.getTradeStatus()) && retry > 1) {
                            // 如果查询不到，继续放入队列
                            RedisUtil.addZSet(TaskEnum.ALIPAY_CHECK.getKey(), (retry - 1) + "-" + outTradeNo, TimeUtils.now() + 10);
                        }
                    }
                } else if (outTradeNo.startsWith(MagicValue.ADD_DEMAND_ORDER_PREFIX)) {
                    Long demandId = Long.valueOf(outTradeNo.replace(MagicValue.ADD_DEMAND_ORDER_PREFIX, ""));
                    Demand demand = demandFeignClient.getDemand(demandId).getData();
                    if (DemandStatusEnum.WAIT_PAY.getValue().equals(demand.getStatus())) {
                        AlipayTradeQueryResponse alipayTradeQueryResponse = alipayService.queryOrder(outTradeNo);
                        if (!"TRADE_SUCCESS".equals(alipayTradeQueryResponse.getTradeStatus()) && retry > 1) {
                            // 如果查询到未支付成功，继续放入队列
                            RedisUtil.addZSet(TaskEnum.ALIPAY_CHECK.getKey(), (retry - 1) + "-" + outTradeNo, TimeUtils.now() + 10);
                        }
                    }
                } else {
                    Long orderId = Long.parseLong(outTradeNo);
                    OrderBasicInfoVO orderBasicInfo = orderFeignClient.getOrderBasicInfo(orderId).getData();
                    if (OrderStatusEnum.PENDING_PAYMENT.getValue().equals(orderBasicInfo.getStatus())) {
                        AlipayTradeQueryResponse alipayTradeQueryResponse = alipayService.queryOrder(outTradeNo);
                        if (!"TRADE_SUCCESS".equals(alipayTradeQueryResponse.getTradeStatus()) && retry > 1) {
                            // 如果查询到未支付成功，继续放入队列
                            RedisUtil.addZSet(TaskEnum.ALIPAY_CHECK.getKey(), (retry - 1) + "-" + orderId, TimeUtils.now() + 10);
                        }
                    }
                }
            }
        }
    }

    private void wechatPayCheck() {
        Set<Object> zSet = RedisUtil.popZSet(TaskEnum.WXPAY_CHECK.getKey(), 0L, TimeUtils.now());
        log.info("wxpay zSet: {}", zSet);
        if (!zSet.isEmpty()) {
            for (Object object : zSet) {
                String[] split = ((String) object).split("-");
                int retry = Integer.parseInt(split[0]);
                String outTradeNo = split[1];
                Transaction transaction = null;
                if (outTradeNo.startsWith(MagicValue.TOP_UP_ORDER_PREFIX)) {
                    Long topUpOrderId = Long.parseLong(outTradeNo.replace(MagicValue.TOP_UP_ORDER_PREFIX, ""));
                    TopUpOrder topUpOrder = topUpOrderAccess.retrieveById(topUpOrderId);
                    if (TopUpOrderStatusEnum.WAIT_PAY.getValue().equals(topUpOrder.getStatus())) {
                        transaction = wxpayService.queryOrder(outTradeNo);
                    }
                } else if (outTradeNo.startsWith(MagicValue.ADD_DEMAND_ORDER_PREFIX)) {
                    Long demandId = Long.parseLong(outTradeNo.replace(MagicValue.ADD_DEMAND_ORDER_PREFIX, ""));
                    Demand demand = demandFeignClient.getDemand(demandId).getData();
                    if (DemandStatusEnum.WAIT_PAY.getValue().equals(demand.getStatus())) {
                        transaction = wxpayService.queryOrder(outTradeNo);
                    }
                } else {
                    Long orderId = Long.parseLong(outTradeNo);
                    OrderBasicInfoVO orderBasicInfo = orderFeignClient.getOrderBasicInfo(orderId).getData();
                    if (OrderStatusEnum.PENDING_PAYMENT.getValue().equals(orderBasicInfo.getStatus())) {
                        transaction = wxpayService.queryOrder(outTradeNo);
                    }
                }
                if (transaction != null && !transaction.getTradeState().equals(Transaction.TradeStateEnum.SUCCESS) && retry > 1) {
                    // 如果查询到未支付成功，继续放入队列
                    RedisUtil.addZSet(TaskEnum.WXPAY_CHECK.getKey(), (retry - 1) + "-" + outTradeNo, TimeUtils.now() + 10);
                }
            }
        }
    }

    private void topUpOrderCheck() {
        Set<Object> zSet = RedisUtil.popZSet(TaskEnum.TOP_UP_CHECK.getKey(), 0L, TimeUtils.now());
        log.info("topUp zSet: {}", zSet);
        if (!zSet.isEmpty()) {
            for (Object object : zSet) {
                Long topUpOrderId = Long.parseLong((String) object);
                TopUpOrder topUpOrder = topUpOrderAccess.retrieveById(topUpOrderId);
                if (topUpOrder != null && topUpOrder.getStatus().equals(TopUpOrderStatusEnum.WAIT_PAY.getValue())) {
                    topUpOrder.setStatus(TopUpOrderStatusEnum.PAY_FAIL.getValue());
                    topUpOrderAccess.updateTopUpOrderStatus(topUpOrderId, TopUpOrderStatusEnum.PAY_FAIL);
                }
            }
        }
    }

    private void afterCoolingOff() {
        Set<Object> zSet = RedisUtil.popZSet(TaskEnum.AFTER_COOLING.getKey(), 0L, TimeUtils.now());
        log.info("afterCoolingOff zSet: {}", zSet);
        if (!zSet.isEmpty()) {
            for (Object object : zSet) {
                Long paymentId = Long.parseLong((String) object);
                walletAccountService.addBalanceAfterCooling(paymentId);
            }
        }
    }
}
