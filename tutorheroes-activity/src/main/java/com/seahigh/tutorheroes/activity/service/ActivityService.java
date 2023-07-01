package com.seahigh.tutorheroes.activity.service;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.activity.DTO.ActivityDTO;
import com.seahigh.tutorheroes.activity.VO.ActivityVO;
import com.seahigh.tutorheroes.activity.access.ActivityAccess;
import com.seahigh.tutorheroes.activity.constant.ActivityTypeEnum;
import com.seahigh.tutorheroes.activity.model.Activity;
import com.seahigh.tutorheroes.activity.task.TaskEnum;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.business.feign.EmailFeignClient;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import com.seahigh.tutorheroes.remote.user.feign.UserFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import io.seata.core.context.RootContext;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @author wangyonggang
 * @date 2023/6/4
 * @description
 */
@Service
@Slf4j
public class ActivityService {
    @Resource
    private ActivityAccess activityAccess;
    @Resource
    private OrderFeignClient orderFeignClient;
    @Resource
    private EmailFeignClient emailFeignClient;
    @Resource
    private UserFeignClient userFeignClient;


//    @Transactional(rollbackFor = Exception.class)
    @GlobalTransactional
    public ServerResponseEntity<ActivityVO> createDelivery(ActivityDTO deliveryDTO) {
        Long orderId = deliveryDTO.getOrderId();

        Activity activity = new Activity();
        activity.setOrderId(orderId);
        activity.setContent(deliveryDTO.getContent());
        activity.setAttachments(String.join(",", deliveryDTO.getAttachments()));
        activity.setType(ActivityTypeEnum.DELIVERY.getValue());
        activity.setMessageSenderId(AuthUserContext.get().getId());
        Activity savedActivity = activityAccess.create(activity);

        // 修改订单状态为 交付待确认
        orderFeignClient.orderDelivered(deliveryDTO.getOrderId());

        // 发送邮件通知客户
        EmailDTO emailDTO = new EmailDTO();
        OrderBasicInfoVO orderBasicInfo = orderFeignClient.getOrderBasicInfo(deliveryDTO.getOrderId());
        String userEmailById = userFeignClient.getUserEmailById(orderBasicInfo.getCustomerId());
        emailDTO.setEmailTo(userEmailById);
        emailDTO.setContent(String.format("%s-%s", AuthUserContext.get().getId(), deliveryDTO.getOrderId()));
        emailFeignClient.sendOrderDeliveredEmail(emailDTO);

        // 先清除之前的定时任务
        Activity latestDelivery = activityAccess.retrieveLastDelivery(orderId);
        if (latestDelivery != null) {
            RedisUtil.removeZSet(TaskEnum.DELIVERY_CONFIRM.getKey(), latestDelivery.getId().toString());
        }
        // 设置定时任务 3 天以后自动确认交付
        RedisUtil.addZSet(TaskEnum.DELIVERY_CONFIRM.getKey(), savedActivity.getId().toString(), savedActivity.getTimeCreated() + 86400 * 3);

        ActivityVO activityVO = BeanUtil.copyProperties(savedActivity, ActivityVO.class);
        if (!savedActivity.getAttachments().isEmpty()) {
            activityVO.setAttachments(List.of(savedActivity.getAttachments().split(",")));
        }

        return ServerResponseEntity.success(activityVO);
    }

    public ServerResponseEntity<List<ActivityVO>> getActivityList(Long orderId) {
        List<Activity> activities = activityAccess.retrieveActivityListByOrderId(orderId);

        List<ActivityVO> activityVOS = new ArrayList<>();
        for (Activity activity : activities) {
            ActivityVO activityVO = BeanUtil.copyProperties(activity, ActivityVO.class);
            if (!activity.getAttachments().isEmpty()) {
                activityVO.setAttachments(List.of(activity.getAttachments().split(",")));
            }
            activityVOS.add(activityVO);
        }
        return ServerResponseEntity.success(activityVOS);
    }

    public ServerResponseEntity<String> deleteDelivery(Long activityId) {
        Activity activity = activityAccess.retrieveActivityById(activityId);
        if (activity == null || !activity.getType().equals(ActivityTypeEnum.DELIVERY.getValue())) {
            return ServerResponseEntity.showFailMsg("交付记录不存在");
        }
        if (activityAccess.deleteDelivery(activityId)) {
            return ServerResponseEntity.success("成功删除交付记录");
        } else {
            return ServerResponseEntity.showFailMsg("删除交付记录失败，请重试！");
        }
    }

    public String extendConfirm(Long deliveryId) {
        Activity activity = activityAccess.retrieveActivityById(deliveryId);
        RedisUtil.removeZSet(TaskEnum.DELIVERY_CONFIRM.getKey(), deliveryId.toString());
        RedisUtil.addZSet(TaskEnum.DELIVERY_CONFIRM.getKey(), deliveryId.toString(), activity.getTimeCreated() + 86400 * 7);
        return "OK";
    }

    public Long getAutoConfirmTime(Long deliveryId) {
        Double score = RedisUtil.getScoreByKeyAndValue(TaskEnum.DELIVERY_CONFIRM.getKey(), deliveryId.toString());
        if (score == null) {
            throw new RuntimeException("交付记录不存在");
        }
        return score.longValue();
    }
}
