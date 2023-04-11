package com.seahigh.tutorheroes.user.access;

import com.seahigh.tutorheroes.user.access.mapper.NotificationSettingMapper;
import com.seahigh.tutorheroes.user.model.user.NotificationSetting;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

@Repository
@Slf4j
public class NotificationSettingAccess {
    @Resource
    private NotificationSettingMapper notificationSettingMapper;

    public void insertNotificationSetting(Long userId) {
        NotificationSetting notificationSetting = new NotificationSetting();
        notificationSetting.setId(userId);
        notificationSetting.setChatroomNotification(true);
        notificationSetting.setOrderActivityNotification(true);
        notificationSetting.setTutorCommentNotification(true);
        notificationSetting.setRateReminderNotification(true);
        notificationSetting.setOrderStatusUpdateNotification(true);
        notificationSetting.setAllowAudio(true);
        notificationSetting.setAllowRealTimeMessage(true);
        notificationSettingMapper.insert(notificationSetting);
    }

    public NotificationSetting retrieveNotificationSetting(Long userId) {
        return notificationSettingMapper.selectById(userId);
    }

    public void updateNotificationSetting(NotificationSetting notificationSetting) {
        notificationSettingMapper.updateById(notificationSetting);
    }
}
