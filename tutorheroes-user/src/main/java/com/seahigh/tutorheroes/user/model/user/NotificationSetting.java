package com.seahigh.tutorheroes.user.model.user;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class NotificationSetting extends BaseModel {

        /**
        * 用户 id 作为主键，因为是一对一映射
        */
        private Long id;

        /**
        * 是否接收聊天室消息
        */
        private Boolean chatroomNotification;

        /**
        * 是否接收订单日志通知
        */
        private Boolean orderActivityNotification;

        /**
        * 是否接收订单状态更新
        */
        private Boolean orderStatusUpdateNotification;

        /**
        * 是否接收评价提醒
        */
        private Boolean rateReminderNotification;

        /**
        * 是否接收 tutor 评语
        */
        private Boolean tutorCommentNotification;

        /**
        * 是否允许在线消息弹出
        */
        private Boolean allowRealTimeMessage;

        /**
        * 是否允许声音
        */
        private Boolean allowAudio;
}
