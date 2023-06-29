package com.seahigh.tutorheroes.user.access.user;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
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

    private final BaseQueryWrapperFactory<UserInvitationLog> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    public UserInvitationLog create(UserInvitationLog userInvitationLog) {
        userInvitationLogMapper.insert(userInvitationLog);
        return userInvitationLog;
    }

    public UserInvitationLog retrieveById(Long id) {
        return userInvitationLogMapper.selectById(id);
    }

    public Integer countInviteeByInviterId(Long userId) {
        QueryWrapper<UserInvitationLog> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("inviter_id", userId);
        return Math.toIntExact(userInvitationLogMapper.selectCount(queryWrapper));
    }
}
