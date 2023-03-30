package com.seahigh.tutorheroes.user.controller;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.user.model.User;
import com.seahigh.tutorheroes.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
public class UserController {

    @Autowired
    private UserService userService;

    private static final Logger log = LoggerFactory.getLogger(ServerResponseEntity.class);

    @PostMapping(value="/user/create")
    public ServerResponseEntity<String> createUser(User user) {
        String userUuid = userService.createUser(user);
        log.info("插入数据: " + userUuid);

        return ServerResponseEntity.success(userUuid);
    }

    // 获取 user 信息
    @GetMapping(value="/user/get/{userUuid}")
    public ServerResponseEntity<User> getUserByUserUuid(@PathVariable("userUuid") String userUuid) {
        User user = userService.getUserByUserUuid(userUuid);
        log.info("查询成功: " + user);
        return ServerResponseEntity.success(user);
    }
}
