package com.seahigh.tutorheroes.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.user.DTO.user.AuthenticationDTO;
import com.seahigh.tutorheroes.user.DTO.user.NotificationSettingDTO;
import com.seahigh.tutorheroes.user.DTO.user.UserQueryDTO;
import com.seahigh.tutorheroes.user.VO.user.NotificationSettingVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.user.model.user.User;
import com.seahigh.tutorheroes.user.service.UserService;
import com.seahigh.tutorheroes.user.utils.Util;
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
        User user = userService.getUserByUserId(Util._userId(userId));
        return ServerResponseEntity.success(BeanUtil.copyProperties(user, UserPublicVO.class));
    }

    @GetMapping("/detail")
    public ServerResponseEntity<UserDetailVO> getUserByUserId(@RequestParam(required = false) Long userId) {
        User user = userService.getUserByUserId(Util._userId(userId));
        return ServerResponseEntity.success(BeanUtil.copyProperties(user, UserDetailVO.class));
    }

    @GetMapping("/public-infos")
    public ServerResponseEntity<List<UserPublicVO>> getUserPublicInfos(@RequestParam List<Long> userIds) {
        return userService.getUserPublicInfoList(userIds);
    }

    @GetMapping("/account-security-setting")
    public ServerResponseEntity<Map<String, Boolean>> getUserAccountSecuritySetting(@RequestParam(required = false) Long userId) {
        User user = userService.getUserByUserId(Util._userId(userId));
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

    @GetMapping("/user-page")
    public ServerResponseEntity<PageVO<UserDetailVO>> getUserPage(@Valid PageDTO pageDTO, UserQueryDTO userQueryDTO) {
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
    public ServerResponseEntity<String> deleteUser(@RequestParam(required = false) Long id, @RequestParam String leaveReasonSelect, @RequestParam String leaveReason) {
        Long userId = Util._userId(id);
        userService.userWriteOff(userId, leaveReasonSelect, leaveReason);
        return ServerResponseEntity.success("注销成功");
    }

    @PutMapping("/email")
    public ServerResponseEntity<String> updateEmail(@RequestBody AuthenticationDTO authenticationDTO) {
        if (authenticationDTO.getEmail() == null) {
            return ServerResponseEntity.showFailMsg("邮箱不能为空");
        }
        return userService.updateEmail(authenticationDTO.getEmail(), authenticationDTO.getVerificationCode());
    }

    @GetMapping("/notification-setting")
    public ServerResponseEntity<NotificationSettingVO> getNotificationSetting(@RequestParam(required = false) Long userId) {
        return userService.getNotificationSetting(Util._userId(userId));
    }

    @PutMapping("/notification-setting")
    public ServerResponseEntity<String> updateNotificationSetting(@Valid @RequestBody NotificationSettingDTO notificationSettingDTO) {
        return userService.updateNotificationSetting(notificationSettingDTO);
    }
}
