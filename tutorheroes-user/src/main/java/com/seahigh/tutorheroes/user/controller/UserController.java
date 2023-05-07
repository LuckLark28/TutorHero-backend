package com.seahigh.tutorheroes.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.user.DTO.user.AuthenticationDTO;
import com.seahigh.tutorheroes.user.DTO.user.NotificationSettingDTO;
import com.seahigh.tutorheroes.user.DTO.user.UserQueryDTO;
import com.seahigh.tutorheroes.user.VO.user.NotificationSettingVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.user.model.user.User;
import com.seahigh.tutorheroes.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    public ServerResponseEntity<UserPublicVO> getUserPublicInfoByUserUuid(@RequestParam(required = false) Long userId) {
        log.info(String.valueOf(AuthUserContext.get().getId()));
        User user = userService.getUserByUserId(userId == null ? AuthUserContext.get().getId() : userId);
        return ServerResponseEntity.success(BeanUtil.copyProperties(user, UserPublicVO.class));
    }

    @GetMapping("/detail")
    public ServerResponseEntity<UserDetailVO> getUserByUserUuid(@RequestParam(required = false) Long userId) {
        User user = userService.getUserByUserId(userId == null ? AuthUserContext.get().getId() : userId);
        return ServerResponseEntity.success(BeanUtil.copyProperties(user, UserDetailVO.class));
    }

    @GetMapping("/public-infos")
    public ServerResponseEntity<List<UserPublicVO>> getUserPublicInfos(@RequestParam List<Long> userIds) {

        return userService.getUserPublicInfoList(userIds);
    }

    @GetMapping("/account-security-setting")
    public ServerResponseEntity<Map<String, Boolean>> getUserAccountSecuritySetting(@RequestParam(required = false) Long userId) {
        User user = userService.getUserByUserId(userId == null ? AuthUserContext.get().getId() : userId);
        Map<String, Boolean> res = new HashMap<>();
        res.put("phone", !user.getPhone().isEmpty());
        res.put("email", !user.getEmail().isEmpty());
        res.put("wechat", !user.getOpenId().isEmpty());
        return ServerResponseEntity.success(res);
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
    public ServerResponseEntity<String> freezeUser(@RequestBody Long userId) {
        return userService.freezeUser(userId);
    }

    @PostMapping("/unfreeze")
    public ServerResponseEntity<String> unfreezeUser(@RequestBody Long userId) {
        return userService.unfreezeUser(userId);
    }

    @DeleteMapping
    public ServerResponseEntity<String> deleteUser(@RequestParam(required = false) String id, @RequestParam String leaveReasonSelect, @RequestParam String leaveReason) {
        Long userId = id == null ? AuthUserContext.get().getId() : Long.parseLong(id);
        userService.userWriteOff(userId, leaveReasonSelect, leaveReason);
        return ServerResponseEntity.success("注销成功");
    }

    @PutMapping("/email")
    public ServerResponseEntity<String> updateEmail(@RequestBody AuthenticationDTO authenticationDTO) {
        return userService.updateEmail(authenticationDTO.getEmail(), authenticationDTO.getVerificationCode());
    }

    @GetMapping("/notification-setting")
    public ServerResponseEntity<NotificationSettingVO> getNotificationSetting(@RequestParam(required = false) String userId) {
        Long userIdParam = userId == null ? AuthUserContext.get().getId() : Long.parseLong(userId);
        return userService.getNotificationSetting(userIdParam);
    }

    @PutMapping("/notification-setting")
    public ServerResponseEntity<String> updateNotificationSetting(@RequestBody NotificationSettingDTO notificationSettingDTO) {
        return userService.updateNotificationSetting(notificationSettingDTO);
    }
}
