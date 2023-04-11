package com.seahigh.tutorheroes.user.VO.user;

import lombok.Data;

@Data
public class NotificationSettingVO {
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
