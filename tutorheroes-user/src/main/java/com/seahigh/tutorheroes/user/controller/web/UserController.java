package com.seahigh.tutorheroes.user.controller.web;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.user.DTO.user.AuthenticationDTO;
import com.seahigh.tutorheroes.user.DTO.user.NotificationSettingDTO;
import com.seahigh.tutorheroes.user.VO.user.NotificationSettingVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.user.constants.GenderEnum;
import com.seahigh.tutorheroes.user.model.user.User;
import com.seahigh.tutorheroes.user.service.UserService;
import com.seahigh.tutorheroes.user.utils.UserBeanUtil;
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
    @Resource
    private UserBeanUtil userBeanUtil;

    @GetMapping
    public ServerResponseEntity<UserPublicVO> getUserPublicInfoByUserId() {
        User user = userService.getUserByUserId(AuthUserContext.get().getId());
        return ServerResponseEntity.success(userBeanUtil.mapModelToUserPublicVO(user));
    }

    @GetMapping("/detail")
    public ServerResponseEntity<UserDetailVO> getUserByUserId() {
        User user = userService.getUserByUserId(AuthUserContext.get().getId());
        return ServerResponseEntity.success(userBeanUtil.mapModelToUserDetailVO(user));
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

    @PutMapping("/basic-info")
    public ServerResponseEntity<String> updateUser(@RequestBody Map<String, String> nicknameAndAvatarAndGender) {
        log.info("nicknameAndAvatarAndGender: {}", nicknameAndAvatarAndGender);
        User user = new User();
        user.setId(AuthUserContext.get().getId());
        user.setNickname(nicknameAndAvatarAndGender.get("nickname"));
        user.setAvatar(nicknameAndAvatarAndGender.get("avatar"));
        user.setGender(GenderEnum.getByName(nicknameAndAvatarAndGender.get("gender")).getValue());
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

    @GetMapping("/invitation-code")
    public ServerResponseEntity<String> getInvitationCode() {
        return ServerResponseEntity.success(Long.toString(AuthUserContext.get().getId(), 36));
    }

    @PutMapping("/invite")
    public ServerResponseEntity<String> invite(@RequestParam String invitationCode) {
        return userService.userInvited(invitationCode);
    }

    @GetMapping("/invite-count")
    public ServerResponseEntity<Integer> getInviteCount() {
        return ServerResponseEntity.success(userService.getInviteCount(AuthUserContext.get().getId()));
    }

}
