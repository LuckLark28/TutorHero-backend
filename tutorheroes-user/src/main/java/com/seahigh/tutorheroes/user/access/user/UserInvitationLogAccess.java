package com.seahigh.tutorheroes.user.access.user;

import com.seahigh.tutorheroes.user.access.mapper.user.UserInvitationLogMapper;
import com.seahigh.tutorheroes.user.model.user.UserInvitationLog;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/6/13
 * @description
 */
@Repository
public class UserInvitationLogAccess {
    @Resource
    private UserInvitationLogMapper userInvitationLogMapper;

    public UserInvitationLog create(UserInvitationLog userInvitationLog) {
        userInvitationLogMapper.insert(userInvitationLog);
        return userInvitationLog;
    }

    public UserInvitationLog retrieveById(Long id) {
        return userInvitationLogMapper.selectById(id);
    }
}
