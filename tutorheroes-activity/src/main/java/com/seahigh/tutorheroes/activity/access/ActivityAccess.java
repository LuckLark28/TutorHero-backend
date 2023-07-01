package com.seahigh.tutorheroes.activity.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.activity.access.mapper.ActivityMapper;
import com.seahigh.tutorheroes.activity.constant.ActivityTypeEnum;
import com.seahigh.tutorheroes.activity.model.Activity;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/4
 * @description
 */
@Repository
public class ActivityAccess {

    @Resource
    private ActivityMapper deliveryMapper;

    private final BaseQueryWrapperFactory<Activity> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    public Activity create(Activity activity) {
        deliveryMapper.insert(activity);
        return activity;
    }

    public List<Activity> retrieveActivityListByOrderId(Long orderId) {
        QueryWrapper<Activity> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("order_id", orderId);
        queryWrapper.orderByDesc("time_created");
        return deliveryMapper.selectList(queryWrapper);
    }

    public List<Activity> retrieveDeliveryList(Long orderId) {
        QueryWrapper<Activity> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("order_id", orderId);
        queryWrapper.eq("type", ActivityTypeEnum.DELIVERY.getValue());
        queryWrapper.orderByDesc("time_created");
        return deliveryMapper.selectList(queryWrapper);
    }

    public Activity retrieveLastDelivery(Long orderId) {
        QueryWrapper<Activity> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("order_id", orderId);
        queryWrapper.eq("type", ActivityTypeEnum.DELIVERY.getValue());
        queryWrapper.orderByDesc("time_created");
        queryWrapper.last("limit 1");
        return deliveryMapper.selectOne(queryWrapper);
    }

    public Boolean updateDeliveryConfirmed(Long id) {
        Activity activity = new Activity();
        activity.setId(id);
        return deliveryMapper.updateById(activity) > 0;
    }

    /**
     * 只有 delivery 才可以被删除
     */
    public Boolean deleteDelivery(Long id) {
        Activity activity = new Activity();
        activity.setId(id);
        activity.setTimeDeleted(TimeUtils.now());
        return deliveryMapper.updateById(activity) > 0;
    }

    public Activity retrieveActivityById(Long activityId) {
        return deliveryMapper.selectById(activityId);
    }
}
