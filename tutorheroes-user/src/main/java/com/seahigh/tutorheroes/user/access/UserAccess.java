package com.seahigh.tutorheroes.user.access;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.user.access.mapper.UserMapper;
import com.seahigh.tutorheroes.user.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

@Repository
@Slf4j
public class UserAccess {
    @Resource
    private UserMapper userMapper;

    private final BaseQueryWrapperFactory<User> userQueryFactory = new BaseQueryWrapperFactory<>();

    public User createUser(User user) {
        user.setUserUuid(IdUtil.simpleUUID());
        userMapper.insert(user);
        return user;
    }

    public User retrieveUserByUuid(String userUuid) {
        QueryWrapper<User> userQueryWrapper = userQueryFactory.getQueryWrapper();
        userQueryWrapper
                .eq("user_uuid", userUuid);
        return userMapper.selectOne(userQueryWrapper);
    }

    public User retrieveUserByEmail(String email) {
        QueryWrapper<User> userQueryWrapper = userQueryFactory.getQueryWrapper();
        userQueryWrapper
                .eq("email", email);
        return userMapper.selectOne(userQueryWrapper);
    }

    public User retrieveUserByPhone(String phone) {
        QueryWrapper<User> userQueryWrapper = userQueryFactory.getQueryWrapper();
        userQueryWrapper
                .eq("phone", phone);
        return userMapper.selectOne(userQueryWrapper);

    }

    public void updateUserByUuid(User user) {
        QueryWrapper<User> userQueryWrapper = userQueryFactory.getQueryWrapper();
        userQueryWrapper
                .eq("user_uuid", user.getUserUuid());
        userMapper.update(user, userQueryWrapper);
    }
}
