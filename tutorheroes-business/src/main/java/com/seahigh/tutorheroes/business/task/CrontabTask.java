package com.seahigh.tutorheroes.business.task;

import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.commons.lang.StringUtils;
import com.seahigh.tutorheroes.business.service.EmailService;
import com.seahigh.tutorheroes.business.util.LoadResouceFile;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.remote.user.feign.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.ognl.IntHashMap;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/6/9
 * @description
 */
@Component
@Slf4j
public class CrontabTask {
    @Resource
    private EmailService emailService;
    @Resource
    private UserFeignClient userFeignClient;

    @Scheduled(cron = "0 0/30 * * * ?")
//    @Scheduled(cron = "0/10 * * * * ?")
    public void task() {
        sendChatNotification();
    }

    private void sendChatNotification() {
        Set<Object> zSet = RedisUtil.popZSet(TaskEnum.CHAT_NOTIFICATION.getKey(), 0L, System.currentTimeMillis());
        log.info("chatNotification zSet: {}", zSet);
        Map<String, ArrayList<String>> map = new HashMap<>();
        if (!zSet.isEmpty()) {
            Set<Long> userIds = new HashSet<>();
            Map<Long, Long> senderTargetIdMap = new HashMap<>();
            for (Object object : zSet) {
                String[] split = ((String) object).split("-");
                Long userId = Long.valueOf(split[0]);
                Long targetId = Long.valueOf(split[1]);
                userIds.add(userId);
                userIds.add(targetId);
                senderTargetIdMap.put(userId, targetId);
                String mapKey = StrUtil.format("{}:{}", userId, targetId);
                ArrayList<String> contentList = map.getOrDefault(mapKey, new ArrayList<>());
                contentList.add("<p>" + split[2] + "</p>");
                map.put(mapKey, contentList);
            }
            List<UserDetailVO> userInfosByIds = userFeignClient.getUserDetailInfosByIds(new ArrayList<>(userIds));
            Map<Long, UserDetailVO> idUserInfoMap = userInfosByIds.stream().collect(Collectors.toMap(e -> Long.valueOf(e.getId()), userPublicVO -> userPublicVO));

            for (Map.Entry<Long, Long> longLongEntry : senderTargetIdMap.entrySet()) {
                Long senderId = longLongEntry.getKey();
                Long targetId = longLongEntry.getValue();
                UserDetailVO userDetailVO = idUserInfoMap.get(senderId);
                String nickname = userDetailVO.getNickname();
                String emailTo = idUserInfoMap.get(targetId).getEmail();
                ArrayList<String> contentList = map.get(StrUtil.format("{}:{}", senderId, targetId));

                EmailDTO emailDTO = new EmailDTO();
                emailDTO.setEmailTo(emailTo);
                emailDTO.setSubject(nickname + " 给您发来了一则新消息");
                String join = String.join("", contentList);
                String emailHtml = LoadResouceFile.loadResourceFileToString("normalMessage.html");
                emailHtml = emailHtml.replace("{message}", join);
                emailHtml = emailHtml.replace("{nickname}", String.format("<a href=\"https://www.tutorhero.top/chatroom?with=%s\">%s</a>", senderId, nickname));
                emailDTO.setContent(emailHtml);
                emailService.sendSingleEmail(emailDTO);
            }
        }
    }
}
