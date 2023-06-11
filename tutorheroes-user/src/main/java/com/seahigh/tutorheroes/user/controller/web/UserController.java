package com.seahigh.tutorheroes.user.controller.web;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.user.DTO.user.AuthenticationDTO;
import com.seahigh.tutorheroes.user.DTO.user.NotificationSettingDTO;
import com.seahigh.tutorheroes.user.VO.user.NotificationSettingVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.user.model.user.User;
import com.seahigh.tutorheroes.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController("webUserController")
@Slf4j
public class UserController {

    @Resource
    private UserService userService;

    @GetMapping
    public ServerResponseEntity<UserPublicVO> getUserPublicInfoByUserId() {
        User user = userService.getUserByUserId(AuthUserContext.get().getId());
        return ServerResponseEntity.success(BeanUtil.copyProperties(user, UserPublicVO.class));
    }

    @GetMapping("/detail")
    public ServerResponseEntity<UserDetailVO> getUserByUserId() {
        User user = userService.getUserByUserId(AuthUserContext.get().getId());
        return ServerResponseEntity.success(BeanUtil.copyProperties(user, UserDetailVO.class));
    }

    @GetMapping("/email")
    public ServerResponseEntity<String> getEmail() {
        return ServerResponseEntity.success(userService.getEmail(AuthUserContext.get().getId()));
    }

    @GetMapping("/account-security-setting")
    public ServerResponseEntity<Map<String, Boolean>> getUserAccountSecuritySetting() {
        User user = userService.getUserByUserId(AuthUserContext.get().getId());
        Map<String, Boolean> res = new HashMap<>();
        res.put("phone", !user.getPhone().isEmpty());
        res.put("email", !user.getEmail().isEmpty());
        res.put("wechat", !user.getOpenId().isEmpty());
        return ServerResponseEntity.success(res);
    }


    @PutMapping
    // TODO 这个接口影响范围太大了，不允许这么高权限的 update 操作
    public ServerResponseEntity<String> updateUser(@RequestBody User user) {
        userService.updateUser(user);
        return ServerResponseEntity.success("更新成功");
    }

    @DeleteMapping
    public ServerResponseEntity<String> deleteUser(@RequestParam String leaveReasonSelect, @RequestParam String leaveReason) {
        userService.userWriteOff(AuthUserContext.get().getId(), leaveReasonSelect, leaveReason);
        return ServerResponseEntity.success("注销成功");
    }

    @PutMapping("/email")
    public ServerResponseEntity<String> updateEmail(@RequestBody AuthenticationDTO authenticationDTO) {
        if (authenticationDTO.getEmail() == null) {
            return ServerResponseEntity.showFailMsg("邮箱不能为空");
        }
        return userService.updateEmail(authenticationDTO.getEmail(), authenticationDTO.getVerificationCode());
    }

    @PutMapping("/phone")
    public ServerResponseEntity<String> updatePhone(@RequestBody AuthenticationDTO authenticationDTO) {
        if (authenticationDTO.getPhone() == null) {
            return ServerResponseEntity.showFailMsg("手机号不能为空");
        }
        return userService.updatePhone(authenticationDTO.getPhone(), authenticationDTO.getVerificationCode());
    }

    @GetMapping("/notification-setting")
    public ServerResponseEntity<NotificationSettingVO> getNotificationSetting() {
        return userService.getNotificationSetting(AuthUserContext.get().getId());
    }

    @PutMapping("/notification-setting")
    public ServerResponseEntity<String> updateNotificationSetting(@Valid @RequestBody NotificationSettingDTO notificationSettingDTO) {
        return userService.updateNotificationSetting(notificationSettingDTO);
    }
}
