package com.seahigh.tutorheroes.user.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.cache.constant.OauthCacheNames;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.remote.payment.feign.CouponFeignClient;
import com.seahigh.tutorheroes.remote.user.DTO.UserQueryDTO;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.user.DTO.user.NotificationSettingDTO;
import com.seahigh.tutorheroes.user.VO.user.NotificationSettingVO;
import com.seahigh.tutorheroes.user.access.user.NotificationSettingAccess;
import com.seahigh.tutorheroes.user.access.user.UserAccess;
import com.seahigh.tutorheroes.user.access.user.UserInvitationLogAccess;
import com.seahigh.tutorheroes.user.access.user.UserWriteOffLogAccess;
import com.seahigh.tutorheroes.user.constants.AuthAccountStatusEnum;
import com.seahigh.tutorheroes.user.model.user.NotificationSetting;
import com.seahigh.tutorheroes.user.model.user.User;
import com.seahigh.tutorheroes.user.model.user.UserInvitationLog;
import com.seahigh.tutorheroes.user.utils.UserBeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class UserService {

    @Resource
    private UserAccess userAccess;
    @Resource
    private NotificationSettingAccess notificationSettingAccess;
    @Resource
    private UserWriteOffLogAccess userWriteOffLogAccess;
    @Resource
    private UserBeanUtil userBeanUtil;
    @Resource
    private UserInvitationLogAccess userInvitationLogAccess;
    @Resource
    private CouponFeignClient couponFeignClient;

    public User getUserByUserId(Long userId) {
        return userAccess.retrieveUserById(userId);
    }

    public List<User> getUserListByIds(List<Long> userIds) {
        return userAccess.retrieveUsersByIds(userIds);
    }

    public String getEmail(Long id) {
        User user = userAccess.retrieveUserById(id);
        return user.getEmail();
    }

    public void updateUser(User user) {
        // TODO 暂时后台管理员没有权限设置，所有人都可以修改
        if (!Objects.equals(SystemTypeEnum.PLATFORM.value(), AuthUserContext.get().getSysType()) && !Objects.equals(user.getId(), AuthUserContext.get().getId())) {
            throw new TutorHeroesException("无权限修改用户信息");
        }
        userAccess.updateUserById(user);
    }

    public ServerResponseEntity<List<UserPublicVO>> getUserPublicInfoList(List<Long> userIds) {
        List<User> users = userAccess.retrieveUsersByIds(userIds);
        log.info(users.toString());
        return ServerResponseEntity.success(userBeanUtil.mapModelToUserPublicVO(users));
    }

    public PageVO<UserDetailVO> getUserPage(PageDTO pageDTO, UserQueryDTO userQueryDTO) {
        Page<User> userPages = userAccess.retrieveUserPage(pageDTO, userQueryDTO);
        PageVO<UserDetailVO> pageVO = new PageVO<>();
        List<User> records = userPages.getRecords();
        BeanUtil.copyProperties(userPages, pageVO);
        pageVO.setList(BeanUtil.copyToList(records, UserDetailVO.class));
        return pageVO;
    }

    public ServerResponseEntity<String> freezeUser(Long userId) {
        if (!Objects.equals(SystemTypeEnum.PLATFORM.value(), AuthUserContext.get().getSysType())) {
            return ServerResponseEntity.showFailMsg("无权限");
        }

        User user = new User();
        user.setId(userId);
        user.setStatus(AuthAccountStatusEnum.DISABLE.value());

        userAccess.updateUserById(user);
        return ServerResponseEntity.success("冻结成功");

    }

    public ServerResponseEntity<String> unfreezeUser(Long userId) {
        if (!Objects.equals(SystemTypeEnum.PLATFORM.value(), AuthUserContext.get().getSysType())) {
            return ServerResponseEntity.showFailMsg("无权限");
        }

        User user = new User();
        user.setId(userId);
        user.setStatus(AuthAccountStatusEnum.NORMAL.value());

        userAccess.updateUserById(user);
        return ServerResponseEntity.success("解冻成功");
    }

    @Transactional(rollbackFor = Exception.class)
    public void userWriteOff(Long userId, String leaveReasonSelect, String leaveReason) {
        if (!Objects.equals(SystemTypeEnum.PLATFORM.value(), AuthUserContext.get().getSysType()) && !Objects.equals(userId, AuthUserContext.get().getId())) {
            throw new TutorHeroesException("无权限注销用户");
        }

        User savedUser = userAccess.retrieveUserById(userId);
        if (savedUser.getIsTutor()) {
            throw new TutorHeroesException("该用户是 TutorHero，不能注销噢～");
        }

        User user = new User();
        user.setId(userId);
        user.setTimeDeleted(TimeUtils.now());
        userAccess.updateUserById(user);
        userWriteOffLogAccess.insertUserWriteOffLog(userId, leaveReasonSelect, leaveReason);
    }

    public ServerResponseEntity<String> updateEmail(String email, String verificationCode) {
        String verificationCodeKey = OauthCacheNames.VERIFICATION_CODE + email;
        String code = RedisUtil.get(verificationCodeKey);
        if (!Objects.equals(verificationCode, code)) {
            return ServerResponseEntity.showFailMsg("验证码不正确");
        }

        if (userAccess.retrieveUserByEmail(email) != null) {
            return ServerResponseEntity.showFailMsg("该邮箱已被注册");
        }

        User user = new User();
        user.setId(AuthUserContext.get().getId());
        user.setEmail(email);
        userAccess.updateUserById(user);

        // 成功后让验证码失效
        RedisUtil.del(verificationCodeKey);
        return ServerResponseEntity.success("修改成功");
    }

    public ServerResponseEntity<String> updatePhone(String phone, String verificationCode) {
        String verificationCodeKey = OauthCacheNames.VERIFICATION_CODE + phone;
        String code = RedisUtil.get(verificationCodeKey);
        if (!Objects.equals(verificationCode, code)) {
            return ServerResponseEntity.showFailMsg("验证码不正确");
        }

        if (userAccess.retrieveUserByPhone(phone) != null) {
            return ServerResponseEntity.showFailMsg("该手机号已被注册");
        }

        User user = new User();
        user.setId(AuthUserContext.get().getId());
        user.setPhone(phone);
        userAccess.updateUserById(user);

        // 成功后让验证码失效
        RedisUtil.del(verificationCodeKey);
        return ServerResponseEntity.success("修改成功");
    }

    public ServerResponseEntity<NotificationSettingVO> getNotificationSetting(Long userId) {
        NotificationSetting notificationSetting = notificationSettingAccess.retrieveNotificationSetting(userId);
        return ServerResponseEntity.success(BeanUtil.copyProperties(notificationSetting, NotificationSettingVO.class));
    }

    public ServerResponseEntity<String> updateNotificationSetting(NotificationSettingDTO notificationSettingDTO) {
        NotificationSetting notificationSetting = new NotificationSetting();
        notificationSetting.setId(AuthUserContext.get().getId());
        switch (notificationSettingDTO.getNotificationField()) {
            case "chatroomNotification":
                notificationSetting.setChatroomNotification(notificationSettingDTO.getNotificationValue());
                break;
            case "orderActivityNotification":
                notificationSetting.setOrderActivityNotification(notificationSettingDTO.getNotificationValue());
                break;
            case "orderStatusUpdateNotification":
                notificationSetting.setOrderStatusUpdateNotification(notificationSettingDTO.getNotificationValue());
                break;
            case "rateReminderNotification":
                notificationSetting.setRateReminderNotification(notificationSettingDTO.getNotificationValue());
                break;
            case "tutorCommentNotification":
                notificationSetting.setTutorCommentNotification(notificationSettingDTO.getNotificationValue());
                break;
            case "allowRealTimeMessage":
                notificationSetting.setAllowRealTimeMessage(notificationSettingDTO.getNotificationValue());
                break;
            case "allowAudio":
                notificationSetting.setAllowAudio(notificationSettingDTO.getNotificationValue());
                break;
            default:
                break;
        }
        notificationSettingAccess.updateNotificationSetting(notificationSetting);
        return ServerResponseEntity.success("修改成功");
    }

    @Transactional
    public ServerResponseEntity<String> userInvited(String invitationCode) {
        long inviterId = Long.parseLong(invitationCode, 0, invitationCode.length(), 36);
        Long inviteeId = AuthUserContext.get().getId();
        if (inviterId == inviteeId) {
            return ServerResponseEntity.showFailMsg("不能邀请自己");
        }
        User inviter = userAccess.retrieveUserById(inviterId);
        if (inviter == null) {
            return ServerResponseEntity.showFailMsg("邀请码无效");
        }

        UserInvitationLog userInvitationLog2 = userInvitationLogAccess.retrieveById(inviteeId);
        if (userInvitationLog2 != null) {
            return ServerResponseEntity.showFailMsg("你已经被邀请过了，快去邀请别人吧～");
        }

        UserInvitationLog userInvitationLog1 = userInvitationLogAccess.retrieveById(inviterId);
        if (userInvitationLog1 != null && Objects.equals(userInvitationLog1.getInviterId(), inviteeId)) {
            return ServerResponseEntity.showFailMsg("不能互相邀请，尝试邀请别的小伙伴吧～");
        }

        UserInvitationLog userInvitationLog = new UserInvitationLog();
        userInvitationLog.setId(inviteeId);
        userInvitationLog.setInviterId(inviterId);
        userInvitationLogAccess.create(userInvitationLog);

        couponFeignClient.giveInviteCouponToUser(inviterId);
        couponFeignClient.giveInviteCouponToUser(inviteeId);

        return ServerResponseEntity.success("OK");
    }

    public Integer getInviteCount(Long userId) {
        return userInvitationLogAccess.countInviteeByInviterId(userId);
    }
}
