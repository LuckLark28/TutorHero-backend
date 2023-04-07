package com.seahigh.tutorheroes.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.user.DTO.UserQueryDTO;
import com.seahigh.tutorheroes.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.remote.user.vo.UserPublicVO;
import com.seahigh.tutorheroes.user.model.User;
import com.seahigh.tutorheroes.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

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

    @GetMapping("/user-list")
    public ServerResponseEntity<PageVO<UserDetailVO>> getUserList(@Valid PageDTO pageDTO, UserQueryDTO userQueryDTO) {
        log.warn(pageDTO.toString());
        log.warn(userQueryDTO.toString());

        return ServerResponseEntity.success(userService.page(pageDTO, userQueryDTO));
    }

    @PostMapping("/freeze")
    public ServerResponseEntity<String> freezeUser(@RequestBody String userUuid) {
        return userService.freezeUser(userUuid);
    }

    @PostMapping("/unfreeze")
    public ServerResponseEntity<String> unfreezeUser(@RequestBody String userUuid) {
        return userService.unfreezeUser(userUuid);
    }

    @DeleteMapping
    public ServerResponseEntity<String> deleteUser(@RequestParam String userUuid) {
        userService.deleteUser(userUuid);
        return ServerResponseEntity.success("删除成功");
    }
}
