package com.seahigh.tutorheroes.activity.task;

import com.seahigh.tutorheroes.activity.access.ActivityAccess;
import com.seahigh.tutorheroes.activity.model.Activity;
import com.seahigh.tutorheroes.activity.service.ActivityService;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Set;

/**
 * @author wangyonggang
 * @date 2023/7/1
 * @description
 */
@Component
@Slf4j
public class CrontabTask {
    @Resource
    private ActivityAccess activityAccess;
    @Resource
    private OrderFeignClient orderFeignClient;

    @Scheduled(cron = "0 0/30 * * * ?")
    public void task() {
        // TODO 这两个最好开线程去做，否则是同步的
        autoConfirmDelivery();

    }

    private void autoConfirmDelivery() {
        Set<Object> zSet = RedisUtil.popZSet(TaskEnum.DELIVERY_CONFIRM.getKey(), 0L, TimeUtils.now());
        log.info("auto confirm delivery zSet: {}", zSet);
        if (!zSet.isEmpty()) {
            for (Object object : zSet) {
                Long deliveryId = Long.valueOf((String) object);
                Activity activity = activityAccess.retrieveActivityById(deliveryId);
                if (activity == null) {
                    continue;
                }
                Long orderId = activity.getOrderId();
                orderFeignClient.orderConfirmDelivered(orderId);
            }
        }
    }
}
