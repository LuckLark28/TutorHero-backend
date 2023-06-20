package com.seahigh.tutorheroes.business.controller;

import com.seahigh.tutorheroes.business.DTO.NotificationDTO;
import com.seahigh.tutorheroes.business.task.TaskEnum;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @author wangyonggang
 * @date 2023/6/9
 * @description
 */
@RestController
@RequestMapping("/notification")
@Slf4j
public class EmailNotificationController {
    @PostMapping("/normal")
    public ServerResponseEntity<String> createNormalChatNotification(@Valid @RequestBody NotificationDTO notificationDTO) {
        log.info("createNormalChatNotification: {}", notificationDTO);
        String value = String.format("%s-%s-%s", AuthUserContext.get().getId(), notificationDTO.getTargetId(), notificationDTO.getMessageContent());
        // 一小时后，如果消息还是未读，则发送邮件
        RedisUtil.addZSet(TaskEnum.CHAT_NOTIFICATION.getKey(), value, System.currentTimeMillis() + 60 * 60 * 1000);
        // 下面是测试
//        RedisUtil.addZSet(TaskEnum.CHAT_NOTIFICATION.getKey(), value, System.currentTimeMillis() + 5000);
        return ServerResponseEntity.success("OK");
    }

}
