package com.seahigh.tutorheroes.payment.task;

import com.alipay.api.response.AlipayTradeQueryResponse;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.payment.service.AlipayService;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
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
    private OrderFeignClient orderFeignClient;

    // 写一个 crontab 表达式 每 30 秒执行一次
    @Scheduled(cron = "0/30 * * * * ?")
    public void aliPayCheck() {
        Set<Object> zSet = RedisUtil.popZSet(TaskEnum.ALIPAY_CHECK.getKey(), 0L, TimeUtils.now());
        if (!zSet.isEmpty()) {
            for (Object object : zSet) {
                String[] split = ((String) object).split("-");
                int retry = Integer.parseInt(split[0]);
                Long orderId = Long.parseLong(split[1]);
                ServerResponseEntity<OrderBasicInfoVO> orderBasicInfo = orderFeignClient.getOrderBasicInfo(orderId);
                if (orderBasicInfo.isSuccess()) {
                    if (OrderStatusEnum.PENDING_PAYMENT.getValue().equals(orderBasicInfo.getData().getStatus())) {
                        AlipayTradeQueryResponse alipayTradeQueryResponse = alipayService.queryOrder(orderId);
                        if (!"TRADE_SUCCESS".equals(alipayTradeQueryResponse.getTradeStatus()) && retry > 1) {
                            // 如果没查询到，继续放入队列
                            RedisUtil.addZSet(TaskEnum.ALIPAY_CHECK.getKey(), (retry - 1) + "-" + orderId, TimeUtils.now() + 30);
                        }
                    }
                }
            }
        }
    }


}
