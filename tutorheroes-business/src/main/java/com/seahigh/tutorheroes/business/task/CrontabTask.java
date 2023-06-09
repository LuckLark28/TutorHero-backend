package com.seahigh.tutorheroes.business.task;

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
    public void task() {
        sendChatNotification();
    }

    private void sendChatNotification() {
        Set<Object> zSet = RedisUtil.popZSet(TaskEnum.CHAT_NOTIFICATION.getKey(), 0L, System.currentTimeMillis());
        log.info("chatNotification zSet: {}", zSet);
        Map<Long, ArrayList<String>> map = new HashMap<>();
        if (!zSet.isEmpty()) {
            List<Long> userIds = new ArrayList<>();
            for (Object object : zSet) {
                String[] split = ((String) object).split("-");
                Long userId = Long.valueOf(split[0]);
                userIds.add(userId);
                ArrayList<String> contentList = map.getOrDefault(userId, new ArrayList<>());
                contentList.add("<p>" + split[1] + "</p>");
                map.put(userId, contentList);
            }
            List<UserDetailVO> userInfosByIds = userFeignClient.getUserDetailInfosByIds(userIds);
            Map<Long, UserDetailVO> idUserInfoMap = userInfosByIds.stream().collect(Collectors.toMap(e -> Long.valueOf(e.getId()), userPublicVO -> userPublicVO));

            for (Map.Entry<Long, UserDetailVO> longUserDetailVOEntry : idUserInfoMap.entrySet()) {
                Long userId = longUserDetailVOEntry.getKey();
                UserDetailVO userDetailVO = longUserDetailVOEntry.getValue();
                String nickname = userDetailVO.getNickname();
                String emailTo = userDetailVO.getEmail();
                ArrayList<String> contentList = map.get(userId);

                EmailDTO emailDTO = new EmailDTO();
                emailDTO.setEmailTo(emailTo);
                emailDTO.setSubject(nickname + " 给您发来了一则新消息");
                String join = String.join("", contentList);
                String emailHtml = LoadResouceFile.loadResourceFileToString("normalMessage.html");
                emailHtml = emailHtml.replace("{message}", join);
                emailHtml = emailHtml.replace("{nickname}", String.format("<a href=\"http://beta.tutorhero.top/chatroom?with=%s\">%s</a>", userId, nickname));
                emailDTO.setContent(emailHtml);
                emailService.sendSingleEmail(emailDTO);
            }
        }
    }
}
