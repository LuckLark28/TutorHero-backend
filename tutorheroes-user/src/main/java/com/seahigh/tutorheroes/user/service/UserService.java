package com.seahigh.tutorheroes.user.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.cache.constant.OauthCacheNames;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.remote.payment.DTO.coupon.CouponUserMapDTO;
import com.seahigh.tutorheroes.remote.payment.constant.CouponTypeEnum;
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
import com.seahigh.tutorheroes.user.constants.GenderEnum;
import com.seahigh.tutorheroes.user.model.tutor.Tutor;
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

    public void updateUser(Long userId, String nickname, String avatar, GenderEnum gender) {
        log.info("UserService#updateUser, userId: {}, nickname: {}, avatar: {}, gender: {}", userId, nickname, avatar, gender.getValue());
        User user = new User();
        user.setId(userId);
        user.setNickname(nickname);
        user.setAvatar(avatar);
        user.setGender(gender.getValue());
        userAccess.updateUserById(user);
    }

    public List<UserPublicVO> getUserPublicInfoList(List<Long> userIds) {
        List<User> users = userAccess.retrieveUsersByIds(userIds);
        return userBeanUtil.mapModelToUserPublicVO(users);
    }

    public PageVO<UserDetailVO> getUserPage(PageDTO pageDTO, UserQueryDTO userQueryDTO) {
        log.info("UserService#getUserPage, pageDTO: {}, userQueryDTO: {}", pageDTO, userQueryDTO);
        Page<User> userPages = userAccess.retrieveUserPage(pageDTO, userQueryDTO);
        log.info("UserService#getUserPage, 查询结果 userPages: {}", userPages);
        PageVO<UserDetailVO> pageVO = new PageVO<>();
        List<User> records = userPages.getRecords();
        BeanUtil.copyProperties(userPages, pageVO);
        pageVO.setList(BeanUtil.copyToList(records, UserDetailVO.class));
        return pageVO;
    }

    public void freezeUser(Long userId) {
        User user = new User();
        user.setId(userId);
        user.setStatus(AuthAccountStatusEnum.DISABLE.value());

        userAccess.updateUserById(user);
    }

    public void unfreezeUser(Long userId) {
        User user = new User();
        user.setId(userId);
        user.setStatus(AuthAccountStatusEnum.NORMAL.value());

        userAccess.updateUserById(user);
    }

    @Transactional(rollbackFor = Exception.class)
    public void userWriteOff(Long userId, String leaveReasonSelect, String leaveReason) {
        User savedUser = userAccess.retrieveUserById(userId);
        if (savedUser.getIsTutor()) {
            throw new TutorHeroesException("该用户是 tutor，不能注销噢～");
        }

        User user = new User();
        user.setId(userId);
        user.setTimeDeleted(TimeUtils.now());
        userAccess.updateUserById(user);
        userWriteOffLogAccess.insertUserWriteOffLog(userId, leaveReasonSelect, leaveReason);
    }

    public void updateEmail(String email, String verificationCode) {
        String verificationCodeKey = OauthCacheNames.VERIFICATION_CODE + email;
        String code = RedisUtil.get(verificationCodeKey);
        if (!Objects.equals(verificationCode, code)) {
            throw new TutorHeroesException("验证码不正确");
        }

        if (userAccess.retrieveUserByEmail(email) != null) {
            throw new TutorHeroesException("该邮箱已被注册");
        }

        User user = new User();
        user.setId(AuthUserContext.get().getId());
        user.setEmail(email);
        userAccess.updateUserById(user);

        // 成功后让验证码失效
        RedisUtil.del(verificationCodeKey);
    }

    public void updatePhone(String phone, String verificationCode) {
        String verificationCodeKey = OauthCacheNames.VERIFICATION_CODE + phone;
        String code = RedisUtil.get(verificationCodeKey);
        if (!Objects.equals(verificationCode, code)) {
            throw new TutorHeroesException("验证码不正确");
        }

        if (userAccess.retrieveUserByPhone(phone) != null) {
            throw new TutorHeroesException("该手机号已被注册");
        }

        User user = new User();
        user.setId(AuthUserContext.get().getId());
        user.setPhone(phone);
        userAccess.updateUserById(user);

        // 成功后让验证码失效
        RedisUtil.del(verificationCodeKey);
    }

    public NotificationSettingVO getNotificationSetting(Long userId) {
        NotificationSetting notificationSetting = notificationSettingAccess.retrieveNotificationSetting(userId);
        return BeanUtil.copyProperties(notificationSetting, NotificationSettingVO.class);
    }

    public void updateNotificationSetting(NotificationSettingDTO notificationSettingDTO) {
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
    }

    @Transactional(rollbackFor = Exception.class)
    public void userInvited(Long inviterId, Long inviteeId) {

        if (inviteeId < inviterId) {
            throw new TutorHeroesException("邀请失败，该用户注册比你早～");
        }

        User inviter = userAccess.retrieveUserById(inviterId);
        if (inviter == null) {
            throw new TutorHeroesException("邀请码无效");
        }

        UserInvitationLog userInvitationLog2 = userInvitationLogAccess.retrieveById(inviteeId);
        if (userInvitationLog2 != null) {
            throw new TutorHeroesException("你已经被邀请过了，快去邀请别人吧～");
        }

        log.info("UserService#userInvited, inviterId: {}, inviteeId: {}", inviterId, inviteeId);

        UserInvitationLog userInvitationLog = new UserInvitationLog();
        userInvitationLog.setId(inviteeId);
        userInvitationLog.setInviterId(inviterId);
        userInvitationLogAccess.create(userInvitationLog);

        CouponUserMapDTO couponUserMapDTO = new CouponUserMapDTO();
        couponUserMapDTO.setCouponId(1673652814233530370L);
        couponUserMapDTO.setCouponType(CouponTypeEnum.DISCOUNT.getValue());
        couponUserMapDTO.setUserId(inviterId);
        couponUserMapDTO.setTimeExpired(TimeUtils.now() + 30 * 86400);
        couponFeignClient.giveCouponToUser(couponUserMapDTO);
        couponUserMapDTO.setUserId(inviteeId);
        couponFeignClient.giveCouponToUser(couponUserMapDTO);
    }

    public Integer getInviteCount(Long userId) {
        return userInvitationLogAccess.countInviteeByInviterId(userId);
    }

    public List<UserPublicVO> getUserByNickname(String nickname) {
        List<User> users = userAccess.retrieveUserByNickname(nickname);
        return userBeanUtil.mapModelToUserPublicVO(users);
    }
}
