package com.seahigh.tutorheroes.user.service.impl;

import cn.hutool.core.util.IdUtil;
import com.seahigh.tutorheroes.user.dao.UserDAO;
import com.seahigh.tutorheroes.user.model.User;
import com.seahigh.tutorheroes.user.service.UserService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserDAO userDAO;

    @Override
    public User createUser(User user) {
        user.setUserUuid(IdUtil.simpleUUID());
        userDAO.createUser(user);
        return user;
    }

    @Override
    public User getUserByUserUuid(String userUuid) {
        return userDAO.getUserByUserUuid(userUuid);
    }

    @Override
    public User getUserByEmail(String email) {
        return userDAO.getUserByEmail(email);
    }

    @Override
    public User getUserByPhone(String phone) {
        return userDAO.getUserByPhone(phone);
    }
}
