package com.seahigh.tutorheroes.business.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.business.DTO.ChatMessageQueryDTO;
import com.seahigh.tutorheroes.business.access.mapper.ChatMessageMapper;
import com.seahigh.tutorheroes.business.constant.ChatMessageObjectNames;
import com.seahigh.tutorheroes.business.constant.MessageReadStatusEnum;
import com.seahigh.tutorheroes.business.model.ChatMessage;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/7/2
 * @description
 */
@Repository
public class ChatMessageAccess {
    @Resource
    private ChatMessageMapper chatMessageMapper;

    private final BaseQueryWrapperFactory<ChatMessage> baseQueryWrapperFactory = new BaseQueryWrapperFactory<>();

    public ChatMessage create(ChatMessage chatMessage) {
        chatMessageMapper.insert(chatMessage);
        return chatMessage;
    }

    public ChatMessage retrieveByMid(String mid) {
        QueryWrapper<ChatMessage> queryWrapper = baseQueryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("msg_uid", mid);
        return chatMessageMapper.selectOne(queryWrapper);
    }

    public Boolean updateChatMessageReadStatus(Long id, MessageReadStatusEnum messageReadStatusEnum) {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setId(id);
        chatMessage.setReadStatus(messageReadStatusEnum.getValue());
        return chatMessageMapper.updateById(chatMessage) > 0;
    }

    public List<ChatMessage> retrieveChatMessages(ChatMessageQueryDTO queryDTO) {
        QueryWrapper<ChatMessage> queryWrapper = baseQueryWrapperFactory.getQueryWrapper();
        queryWrapper.or(wq -> wq.eq("to_user_id", queryDTO.getFromUserId()).eq("from_user_id", queryDTO.getToUserId()));
        queryWrapper.or(wq -> wq.eq("to_user_id", queryDTO.getToUserId()).eq("from_user_id", queryDTO.getFromUserId()));
        queryWrapper.ge("time_created", queryDTO.getTimeFrom());
        queryWrapper.le("time_created", queryDTO.getTimeTo());

        return chatMessageMapper.selectList(queryWrapper);
    }

    public List<ChatMessage> retrieveChatMessages(Long userId, Long targetUserId, ChatMessageObjectNames objectName) {
        QueryWrapper<ChatMessage> queryWrapper = baseQueryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("from_user_id", userId);
        queryWrapper.eq("to_user_id", targetUserId);
        queryWrapper.eq("object_name", objectName.getName());
        queryWrapper.ge("time_created", TimeUtils.now() - 86400 * 7);
        return chatMessageMapper.selectList(queryWrapper);
    }
}
