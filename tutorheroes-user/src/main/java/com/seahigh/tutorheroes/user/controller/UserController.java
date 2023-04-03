package com.seahigh.tutorheroes.user.controller;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.user.model.User;
import com.seahigh.tutorheroes.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    private static final Logger log = LoggerFactory.getLogger(ServerResponseEntity.class);

    @GetMapping("/ping")
    public ServerResponseEntity<String> ping() {
        log.info("ping");
        return ServerResponseEntity.success("user pong");
    }

    // 获取 user 信息
    @GetMapping(value="/get/{userUuid}")
    public ServerResponseEntity<User> getUserByUserUuid(@PathVariable("userUuid") String userUuid) {
        User user = userService.getUserByUserUuid(userUuid);
        log.info("查询成功: " + user);
        return ServerResponseEntity.success(user);
    }
}
