package com.seahigh.tutorheroes.user.controller.web;

import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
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
        String nickname = nicknameAndAvatarAndGender.get("nickname");
        if (nickname.length() > 32) {
            return ServerResponseEntity.showFailMsg("昵称长度太长啦～");
        }
        String avatar = nicknameAndAvatarAndGender.get("avatar");
        GenderEnum gender = GenderEnum.getByName(nicknameAndAvatarAndGender.get("gender"));
        userService.updateUser(AuthUserContext.get().getId(), nickname, avatar, gender);
        return ServerResponseEntity.success("更新成功");
    }

    @DeleteMapping
    public ServerResponseEntity<String> deleteUser(@RequestParam String leaveReasonSelect, @RequestParam String leaveReason) {
        userService.userWriteOff(AuthUserContext.get().getId(), leaveReasonSelect, leaveReason);
        return ServerResponseEntity.success("OK");
    }

    @PutMapping("/email")
    public ServerResponseEntity<String> updateEmail(@RequestBody AuthenticationDTO authenticationDTO) {
        if (authenticationDTO.getEmail() == null) {
            return ServerResponseEntity.showFailMsg("邮箱不能为空");
        }
        userService.updateEmail(authenticationDTO.getEmail(), authenticationDTO.getVerificationCode());
        return ServerResponseEntity.success("OK");
    }

    @PutMapping("/phone")
    public ServerResponseEntity<String> updatePhone(@RequestBody AuthenticationDTO authenticationDTO) {
        if (authenticationDTO.getPhone() == null) {
            return ServerResponseEntity.showFailMsg("手机号不能为空");
        }
        userService.updatePhone(authenticationDTO.getPhone(), authenticationDTO.getVerificationCode());
        return ServerResponseEntity.success("OK");
    }

    @GetMapping("/notification-setting")
    public ServerResponseEntity<NotificationSettingVO> getNotificationSetting() {
        return ServerResponseEntity.success(userService.getNotificationSetting(AuthUserContext.get().getId()));
    }

    @PutMapping("/notification-setting")
    public ServerResponseEntity<String> updateNotificationSetting(@Valid @RequestBody NotificationSettingDTO notificationSettingDTO) {
        userService.updateNotificationSetting(notificationSettingDTO);
        return ServerResponseEntity.success("OK");
    }

    @GetMapping("/invitation-code")
    public ServerResponseEntity<String> getInvitationCode() {
        return ServerResponseEntity.success(Long.toString(AuthUserContext.get().getId(), 36));
    }

    @PutMapping("/invite")
    public ServerResponseEntity<String> invite(@RequestParam String invitationCode) {
        long inviterId = Long.parseLong(invitationCode, 0, invitationCode.length(), 36);
        Long inviteeId = AuthUserContext.get().getId();
        if (inviterId == inviteeId) {
            throw new TutorHeroesException("不能邀请自己");
        }
        userService.userInvited(inviterId, inviteeId);
        return ServerResponseEntity.success("OK");
    }

    @GetMapping("/invite-count")
    public ServerResponseEntity<Integer> getInviteCount() {
        return ServerResponseEntity.success(userService.getInviteCount(AuthUserContext.get().getId()));
    }

}
