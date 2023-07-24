package com.seahigh.tutorheroes.user.access.user;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.database.util.PageUtil;
import com.seahigh.tutorheroes.remote.user.DTO.UserQueryDTO;
import com.seahigh.tutorheroes.user.access.mapper.user.UserMapper;
import com.seahigh.tutorheroes.user.model.tutor.Tutor;
import com.seahigh.tutorheroes.user.model.user.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

@Repository
@Slf4j
public class UserAccess {
    @Resource
    private UserMapper userMapper;

    private final BaseQueryWrapperFactory<User> userQueryFactory = new BaseQueryWrapperFactory<>();

    private final PageUtil<User, UserQueryDTO> pageUtil = new PageUtil<>();

    public User createUser(User user) {
        userMapper.insert(user);
        return user;
    }

    public void updateUserById(User user) {
        userMapper.updateById(user);
    }

    public User retrieveUserById(Long userId) {
        QueryWrapper<User> userQueryWrapper = userQueryFactory.getQueryWrapper();
        userQueryWrapper
                .eq("id", userId);
        return userMapper.selectOne(userQueryWrapper);
    }

    public List<User> retrieveUsersByIds(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Collections.emptyList();
        }
        QueryWrapper<User> userQueryWrapper = userQueryFactory.getQueryWrapper();
        userQueryWrapper.in("id", userIds);
        return userMapper.selectList(userQueryWrapper);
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

    public Page<User> retrieveUserPage(PageDTO pageDTO, UserQueryDTO userQueryDTO) {
        Page<User> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());

        QueryWrapper<User> userQueryWrapper = pageUtil.retrievePage(pageDTO, userQueryDTO);
        userQueryWrapper.orderByDesc("id");

        return userMapper.selectPage(page, userQueryWrapper);
    }

    public List<User> retrieveUserByNickname(String nickname) {
        QueryWrapper<User> queryWrapper = userQueryFactory.getQueryWrapper();
        queryWrapper.like("nickname", nickname);
        return userMapper.selectList(queryWrapper);
    }
}
