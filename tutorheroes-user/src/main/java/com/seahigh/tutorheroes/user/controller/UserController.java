package com.seahigh.tutorheroes.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.user.model.User;
import com.seahigh.tutorheroes.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {

    @Resource
    private UserService userService;


    @GetMapping("/ping")
    public ServerResponseEntity<String> ping() {
        return ServerResponseEntity.success("user pong");
    }

    // 获取 user 信息
    @GetMapping()
    public ServerResponseEntity<UserPublicVO> getUserPublicInfoByUserUuid(@RequestParam String userUuid) {
        User user = userService.getUserByUserUuid(userUuid);
        return ServerResponseEntity.success(BeanUtil.copyProperties(user, UserPublicVO.class));
    }

    @GetMapping("/detail")
    public ServerResponseEntity<User> getUserByUserUuid(@RequestParam String userUuid) {
        User user = userService.getUserByUserUuid(userUuid);
        return ServerResponseEntity.success(user);
    }


    @PutMapping
    public ServerResponseEntity<String> updateUser(@RequestBody User user) {
        userService.updateUser(user);
        return ServerResponseEntity.success("更新成功");
    }
}
