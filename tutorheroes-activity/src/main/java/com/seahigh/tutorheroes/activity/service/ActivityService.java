package com.seahigh.tutorheroes.activity.service;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.activity.DTO.ActivityDTO;
import com.seahigh.tutorheroes.activity.VO.ActivityVO;
import com.seahigh.tutorheroes.activity.access.ActivityAccess;
import com.seahigh.tutorheroes.activity.constant.ActivityTypeEnum;
import com.seahigh.tutorheroes.activity.model.Activity;
import com.seahigh.tutorheroes.activity.strategy.ActivityStrategy;
import com.seahigh.tutorheroes.activity.strategy.DeliveryStrategy;
import com.seahigh.tutorheroes.activity.strategy.RevisionStrategy;
import com.seahigh.tutorheroes.security.AuthUserContext;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author wangyonggang
 * @date 2023/6/4
 * @description
 */
@Service
@Slf4j
public class ActivityService {
    @Resource
    private final ActivityAccess activityAccess;

    private final Map<Integer, ActivityStrategy> activityStrategyMap = new HashMap<>();

    public ActivityService(ActivityAccess activityAccess, DeliveryStrategy deliveryStrategy, RevisionStrategy revisionStrategy) {
        this.activityAccess = activityAccess;
        activityStrategyMap.put(ActivityTypeEnum.DELIVERY.getValue(), deliveryStrategy);
        activityStrategyMap.put(ActivityTypeEnum.REVISION.getValue(), revisionStrategy);
        log.info("activityStrategyMap: {}", activityStrategyMap);
    }

    @GlobalTransactional
    public ActivityVO createActivity(ActivityDTO activityDTO) {
        Long orderId = activityDTO.getOrderId();

        Activity activity = new Activity();
        activity.setOrderId(orderId);
        activity.setContent(activityDTO.getContent());
        activity.setAttachments(String.join(",", activityDTO.getAttachments()));
        activity.setType(activityDTO.getType());
        activity.setMessageSenderId(AuthUserContext.get().getId());
        Activity savedActivity = activityAccess.create(activity);

        // 不同的 activity 有不同的副作用
        log.info("activityStrategyMap: {}", activityStrategyMap);
        activityStrategyMap.get(activity.getType()).doActivity(activityDTO);

        ActivityVO activityVO = BeanUtil.copyProperties(savedActivity, ActivityVO.class);
        if (!savedActivity.getAttachments().isEmpty()) {
            activityVO.setAttachments(List.of(savedActivity.getAttachments().split(",")));
        }

        return activityVO;
    }

    public List<ActivityVO> getActivityList(Long orderId) {


        List<Activity> activities = activityAccess.retrieveActivityListByOrderId(orderId);
        if (activities.isEmpty()) {
            return Collections.emptyList();
        }

        List<ActivityVO> activityVOList = new ArrayList<>();
        for (Activity activity : activities) {
            ActivityVO activityVO = BeanUtil.copyProperties(activity, ActivityVO.class);
            if (!activity.getAttachments().isEmpty()) {
                activityVO.setAttachments(List.of(activity.getAttachments().split(",")));
            }
            activityVOList.add(activityVO);
        }
        return activityVOList;
    }
}
