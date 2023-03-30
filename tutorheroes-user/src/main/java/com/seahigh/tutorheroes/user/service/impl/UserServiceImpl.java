package com.seahigh.tutorheroes.user.service.impl;

import com.seahigh.tutorheroes.user.dao.UserDAO;
import com.seahigh.tutorheroes.user.model.User;
import com.seahigh.tutorheroes.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;

public class UserServiceImpl implements UserService {

    @Autowired
    private UserDAO userDAO;

    @Override
    public String createUser(User user) {
        userDAO.createUser(user);
        return user.getUserUuid();
    }

    @Override
    public User getUserByUserUuid(String userUuid) {
        return userDAO.getUserByUserUuid(userUuid);
    }
}
