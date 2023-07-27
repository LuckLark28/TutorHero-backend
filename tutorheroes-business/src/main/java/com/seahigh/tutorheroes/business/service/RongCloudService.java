package com.seahigh.tutorheroes.business.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.seahigh.tutorheroes.business.DTO.ChatMessageQueryDTO;
import com.seahigh.tutorheroes.business.VO.AttachmentVO;
import com.seahigh.tutorheroes.business.VO.ChatMessageVO;
import com.seahigh.tutorheroes.business.VO.UserChatVO;
import com.seahigh.tutorheroes.business.access.ChatMessageAccess;
import com.seahigh.tutorheroes.business.access.UserChatAccess;
import com.seahigh.tutorheroes.business.constant.ChatMessageObjectNames;
import com.seahigh.tutorheroes.business.constant.MessageReadStatusEnum;
import com.seahigh.tutorheroes.business.model.ChatMessage;
import com.seahigh.tutorheroes.business.model.UserChat;
import com.seahigh.tutorheroes.business.task.TaskEnum;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.remote.user.feign.UserFeignClient;
import io.rong.RongCloud;
import io.rong.models.message.ExpansionModel;
import io.rong.models.response.ResponseResult;
import io.seata.core.context.RootContext;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.lionsoul.ip2region.xdb.Searcher;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/9
 * @description
 */
@Service
@Slf4j
public class RongCloudService {
    @Resource
    public UserChatAccess userChatAccess;
    @Resource
    private UserFeignClient userFeignClient;
    @Resource
    private Searcher ip2RegionSearcher;
    @Resource
    private ChatMessageAccess chatMessageAccess;
    @Resource
    private RongCloud rongCloud;

    public ServerResponseEntity<UserChatVO> createUserChat(Long userId) {
        UserChat userChat = new UserChat();
        userChat.setId(userId);
        userChatAccess.create(userChat);
        return ServerResponseEntity.success(BeanUtil.copyProperties(userChat, UserChatVO.class));
    }

    public ServerResponseEntity<UserChatVO> getUserChat(Long userId) {
        UserChat userChat = userChatAccess.retrieveUserChatById(userId);
        // 用户不存在，新增用户
        if (userChat == null) {
            UserPublicVO userData = userFeignClient.getUserPublicInfoByUserId(userId);
            if (userData == null) {
                return ServerResponseEntity.showFailMsg("用户不存在");
            }
            userChat = new UserChat();
            userChat.setId(userId);
            userChatAccess.create(userChat);
        }
        return ServerResponseEntity.success(BeanUtil.copyProperties(userChat, UserChatVO.class));
    }

    public ServerResponseEntity<String> updateLastLogin(Long userId, String remoteAddr, Integer timeZoneOffset) {
        log.info("更新用户 {} 最后登录时间", userId);
        UserChat userChat = userChatAccess.retrieveUserChatById(userId);
        if (userChat == null) {
            UserChat toSave = new UserChat();
            toSave.setId(userId);
            toSave.setLastLoginIp(remoteAddr);
            toSave.setLastLoginTime(TimeUtils.now());
            toSave.setTimezoneOffset(timeZoneOffset);
            userChatAccess.create(toSave);
        } else {
            userChatAccess.updateLastLoginTime(userId, TimeUtils.now(), remoteAddr, timeZoneOffset);
        }
        return ServerResponseEntity.success("更新成功");
    }

    public ServerResponseEntity<UserChatVO> getLastLogin(Long userId) {
        UserChat userChat = userChatAccess.retrieveUserChatById(userId);
        UserChatVO userChatVO = BeanUtil.copyProperties(userChat, UserChatVO.class);
        userChatVO.setCountry(_getCountry(userChat.getLastLoginIp()));
        return ServerResponseEntity.success(userChatVO);
    }

    public void syncChatMessageFromRongCloud(ChatMessage chatMessage) {
        log.info(chatMessage.toString());
        chatMessageAccess.create(chatMessage);

        // 10分钟 后，如果消息还是未读，则发送邮件
        if (ChatMessageObjectNames.NORMAL.getName().equals(chatMessage.getObjectName())) {
            JSONObject content = JSONObject.parseObject(chatMessage.getContent());
            String text = content.getString("text");
            if (StrUtil.isBlank(text)) {
                return;
            }
            String value = StrUtil.format("{}-{}-{}", chatMessage.getFromUserId(), chatMessage.getToUserId(), text);
            RedisUtil.addZSet(TaskEnum.CHAT_NOTIFICATION.getKey(), value, TimeUtils.now() + 600);
        }
    }

    public void updateMessageReadStatus(String mid) {
        ChatMessage chatMessage = chatMessageAccess.retrieveByMid(mid);
        if (chatMessage == null || !chatMessageAccess.updateChatMessageReadStatus(chatMessage.getId(), MessageReadStatusEnum.READ)) {
            throw new RuntimeException("更新消息状态失败");
        }
        RedisUtil.removeZSet(TaskEnum.CHAT_NOTIFICATION.getKey(), StrUtil.format("{}-{}-*", chatMessage.getFromUserId(), chatMessage.getToUserId()));
    }

    private String _getCountry(String ip) {
        try {
            String region = ip2RegionSearcher.search(ip);
            log.info(region);
            return region.split("\\|")[0];
        } catch (Exception e) {
            return "未知";
        }
    }

    public List<ChatMessageVO> getChatMessages(ChatMessageQueryDTO queryDTO) {

        List<ChatMessage> chatMessages = chatMessageAccess.retrieveChatMessages(queryDTO);
        List<ChatMessageVO> chatMessageVOList = new ArrayList<>();
        for (ChatMessage chatMessage : chatMessages) {
            ChatMessageVO chatMessageVO = BeanUtil.copyProperties(chatMessage, ChatMessageVO.class);
            JSONObject content = JSONObject.parseObject(chatMessage.getContent());
            chatMessageVO.setText(content.getString("text"));
            JSONArray fileUrls = content.getJSONArray("attachments");
            chatMessageVO.setFileUrls(fileUrls.toJavaList(AttachmentVO.class));
            chatMessageVO.setMessageType(ChatMessageObjectNames.getByName(chatMessage.getObjectName()).getDescription());
            chatMessageVOList.add(chatMessageVO);
        }
        return chatMessageVOList;
    }

    @SneakyThrows
    public void updateCustomOfferExtension(Long customOfferId, Long userId, Long targetUserId, Integer status) {
        log.info(RootContext.getXID());
        log.info("更新自定义订单 {} 扩展信息", customOfferId);
        List<ChatMessage> chatMessages = chatMessageAccess.retrieveChatMessages(userId, targetUserId, ChatMessageObjectNames.CUSTOM_OFFER);
        for (ChatMessage chatMessage : chatMessages) {
            JSONObject content = JSONObject.parseObject(chatMessage.getContent());
            if (content.getLong("id").equals(customOfferId)) {
                ExpansionModel msg = new ExpansionModel();
                msg.setMsgUID(chatMessage.getMsgUid());

                msg.setUserId(String.valueOf(userId));
                msg.setTargetId(String.valueOf(targetUserId));
                msg.setConversationType(1);
                HashMap<String, String> kv = new HashMap<>();
                kv.put("orderStatus", String.valueOf(status));
                msg.setExtraKeyVal(kv);

                ResponseResult result = rongCloud.expansion.set(msg);

                log.info(result.toString());
                return;
            }
        }
        throw new TutorHeroesException("找不到对应offer的消息: " + customOfferId);
    }
}
