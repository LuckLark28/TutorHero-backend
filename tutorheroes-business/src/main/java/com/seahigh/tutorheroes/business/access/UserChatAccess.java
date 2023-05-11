package com.seahigh.tutorheroes.business.access;

import com.seahigh.tutorheroes.business.access.mapper.UserChatMapper;
import com.seahigh.tutorheroes.business.model.UserChat;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/5/9
 * @description
 */
@Repository
public class UserChatAccess {
    @Resource
    private UserChatMapper userChatMapper;

    public UserChat create(UserChat userChat) {
        userChatMapper.insert(userChat);
        return userChat;
    }

    public UserChat retrieveUserChatById(Long id) {
        return userChatMapper.selectById(id);
    }

    public void updateLastLoginTime(Long userId, Long now) {
        UserChat userChat = new UserChat();
        userChat.setId(userId);
        userChat.setLastLoginTime(now);
        userChatMapper.updateById(userChat);
    }
}
