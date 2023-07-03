package com.seahigh.tutorheroes.activity.strategy;

import com.seahigh.tutorheroes.activity.DTO.ActivityDTO;
import com.seahigh.tutorheroes.activity.access.ActivityAccess;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.business.feign.EmailFeignClient;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/7/2
 * @description
 */
@Component
public class DeliveryStrategy implements ActivityStrategy {
    @Resource
    private OrderFeignClient orderFeignClient;
    @Resource
    private EmailFeignClient emailFeignClient;

    @Override
    public String doActivity(ActivityDTO activityDTO) {
        // 修改订单状态
        orderFeignClient.orderDelivered(activityDTO.getOrderId());

        // 发送邮件通知客户
        EmailDTO emailDTO = new EmailDTO();
        OrderBasicInfoVO orderBasicInfo = orderFeignClient.getOrderBasicInfo(activityDTO.getOrderId()).getData();
        emailDTO.setContent(String.format("%s-%s-%s", orderBasicInfo.getCustomerId(), AuthUserContext.get().getId(), activityDTO.getOrderId()));
        emailFeignClient.sendOrderDeliveredEmail(emailDTO);

        return "OK";
    }
}
