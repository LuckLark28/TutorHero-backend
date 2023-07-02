package com.seahigh.tutorheroes.activity.strategy;

import com.seahigh.tutorheroes.activity.DTO.ActivityDTO;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.remote.business.feign.EmailFeignClient;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/7/2
 * @description
 */
@Component
public class RevisionStrategy implements ActivityStrategy {
    @Resource
    private OrderFeignClient orderFeignClient;
    @Resource
    private EmailFeignClient emailFeignClient;

    @Override
    public String doActivity(ActivityDTO activityDTO) {
        // 需要更新订单状态
        orderFeignClient.orderNeedReviewed(activityDTO.getOrderId());

        // TODO 发送邮件
        return "OK";
    }
}
