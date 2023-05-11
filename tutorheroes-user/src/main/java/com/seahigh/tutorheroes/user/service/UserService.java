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
import com.seahigh.tutorheroes.common.utils.EnglishNameGenerator;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.security.bo.TokenInfoBO;
import com.seahigh.tutorheroes.security.bo.UserInfoInTokenBO;
import com.seahigh.tutorheroes.user.DTO.user.AuthenticationDTO;
import com.seahigh.tutorheroes.user.DTO.user.NotificationSettingDTO;
import com.seahigh.tutorheroes.user.DTO.user.RefreshTokenDTO;
import com.seahigh.tutorheroes.user.DTO.user.UserQueryDTO;
import com.seahigh.tutorheroes.user.VO.user.NotificationSettingVO;
import com.seahigh.tutorheroes.user.VO.user.TokenInfoVO;
import com.seahigh.tutorheroes.user.access.NotificationSettingAccess;
import com.seahigh.tutorheroes.user.access.UserAccess;
import com.seahigh.tutorheroes.user.access.UserWriteOffLogAccess;
import com.seahigh.tutorheroes.user.asyncTasks.SendEmailTask;
import com.seahigh.tutorheroes.user.constants.AuthAccountStatusEnum;
import com.seahigh.tutorheroes.security.TokenManager;
import com.seahigh.tutorheroes.user.model.user.NotificationSetting;
import com.seahigh.tutorheroes.user.model.user.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class UserService {

    private final int VERIFICATION_EXPIRE_TIME = 60 * 60 * 10; // 10 分钟

    @Resource
    private TokenManager tokenManager;

    @Resource
    private UserAccess userAccess;

    @Resource
    private NotificationSettingAccess notificationSettingAccess;

    @Resource
    private UserWriteOffLogAccess userWriteOffLogAccess;

    private final ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(10, 20, 60L, TimeUnit.SECONDS, new LinkedBlockingQueue<>());
//    @Resource
//    private RocketMQTemplate verificationNotifyTemplate;

    public User getUserByUserId(Long userId) {
        return userAccess.retrieveUserById(userId);
    }

    public User getUserByEmail(String email) {
        return userAccess.retrieveUserByEmail(email);
    }

    public User getUserByPhone(String phone) {
        return userAccess.retrieveUserByPhone(phone);
    }

    public void updateUser(User user) {
        // TODO 暂时后台管理员没有权限设置，所有人都可以修改
        if (!Objects.equals(SystemTypeEnum.PLATFORM.value(), AuthUserContext.get().getSysType()) && !Objects.equals(user.getId(), AuthUserContext.get().getId())) {
            throw new TutorHeroesException("无权限修改用户信息");
        }
        userAccess.updateUserById(user);
    }

    public ServerResponseEntity<String> sendEmailVerificationCode(String email) {
        if (VERIFICATION_EXPIRE_TIME - RedisUtil.getExpire(OauthCacheNames.VERIFICATION_CODE + email) < 60) {
            return ServerResponseEntity.showFailMsg("发送验证码过于频繁，请稍后再试");
        }
        String code = _generateVerificationCode();

        String verificationCodeKey = OauthCacheNames.VERIFICATION_CODE + email;
        RedisUtil.set(verificationCodeKey, code, VERIFICATION_EXPIRE_TIME); // 10 分钟有效
        log.info("验证码：{}", code);
        if (!email.contains("tutorheroes.com")) {
            _asyncSendEmailVerificationCode(email, code);
        }

        return ServerResponseEntity.success("验证码发送成功");
    }

    public ServerResponseEntity<String> sendPhoneVerificationCode(String phone) {
        if (VERIFICATION_EXPIRE_TIME - RedisUtil.getExpire(OauthCacheNames.VERIFICATION_CODE + phone) < 60) {
            return ServerResponseEntity.showFailMsg("发送验证码过于频繁，请稍后再试");
        }

        String code = _generateVerificationCode();

        String verificationCodeKey = OauthCacheNames.VERIFICATION_CODE + phone;
        RedisUtil.set(verificationCodeKey, code, VERIFICATION_EXPIRE_TIME); // 10 分钟有效

        _asyncSendPhoneVerificationCode(phone, code);

        return ServerResponseEntity.success(code);
    }

    public ServerResponseEntity<TokenInfoVO> login(AuthenticationDTO authenticationDTO) {
        if ("debug@debug.com".equals(authenticationDTO.getEmail())) {
            // 调试模式
            UserInfoInTokenBO userInfoInTokenBO = new UserInfoInTokenBO();
            userInfoInTokenBO.setId(1644496269906939904L);
            userInfoInTokenBO.setSysType(SystemTypeEnum.PLATFORM.value());
            TokenInfoBO tokenInfoBO = tokenManager.storeAccessToken(userInfoInTokenBO);
            return ServerResponseEntity.success(BeanUtil.copyProperties(tokenInfoBO, TokenInfoVO.class));
        }
        User user = authenticationDTO.getEmail() != null ? userAccess.retrieveUserByEmail(authenticationDTO.getEmail()) : userAccess.retrieveUserByPhone(authenticationDTO.getPhone());

        if (user != null && Objects.equals(user.getStatus(), AuthAccountStatusEnum.DISABLE.value())) {
            return ServerResponseEntity.showFailMsg("用户已禁用，请联系客服");
        }

        // 校验验证码
        String verificationCodeKey = OauthCacheNames.VERIFICATION_CODE + (authenticationDTO.getEmail() == null ? authenticationDTO.getPhone() : authenticationDTO.getEmail());
        String code = RedisUtil.get(verificationCodeKey);
        if (!Objects.equals(authenticationDTO.getVerificationCode(), code)) {
            return ServerResponseEntity.showFailMsg("验证码不正确");
        }

        if (user == null) {
            // 用户不存在，创建用户
            user = _createNewUser(BeanUtil.copyProperties(authenticationDTO, User.class));
        }

        UserInfoInTokenBO userInfoInTokenBO = BeanUtil.copyProperties(user, UserInfoInTokenBO.class);
        userInfoInTokenBO.setSysType(authenticationDTO.getSysType());

        TokenInfoBO tokenInfoBO = tokenManager.storeAccessToken(userInfoInTokenBO);
        TokenInfoVO tokenInfoVO = BeanUtil.copyProperties(tokenInfoBO, TokenInfoVO.class);

        // 登陆成功后让验证码失效
        RedisUtil.del(verificationCodeKey);

        return ServerResponseEntity.success(tokenInfoVO);
    }

    @Transactional(rollbackFor = Exception.class)
    protected User _createNewUser(User newUser) {
        newUser.setNickname(EnglishNameGenerator.generate());
        User user = userAccess.createUser(newUser);
        notificationSettingAccess.insertNotificationSetting(user.getId());
        return user;
    }

    public ServerResponseEntity<TokenInfoVO> logout() {
        UserInfoInTokenBO userInfoInToken = AuthUserContext.get();
        // 删除该用户在该系统的token
        tokenManager.deleteAllToken(userInfoInToken.getSysType().toString(), userInfoInToken.getId());
        return ServerResponseEntity.success();
    }

    public ServerResponseEntity<TokenInfoVO> refreshToken(RefreshTokenDTO refreshTokenDTO) {
        TokenInfoBO tokenInfoBO = tokenManager
                .refreshToken(refreshTokenDTO.getRefreshToken());
        if (tokenInfoBO == null) {
            return ServerResponseEntity.showFailMsg("refreshToken无效");
        }
        return ServerResponseEntity.success(BeanUtil.copyProperties(tokenInfoBO, TokenInfoVO.class));
    }

    public ServerResponseEntity<List<UserPublicVO>> getUserPublicInfoList(List<Long> userIds) {
        List<User> users = userAccess.retrieveUsersByIds(userIds);
        return ServerResponseEntity.success(BeanUtil.copyToList(users, UserPublicVO.class));
    }

    public PageVO<UserDetailVO> page(PageDTO pageDTO, UserQueryDTO userQueryDTO) {
        PageVO<UserDetailVO> pageVO = new PageVO<>();
        Page<User> userPages = userAccess.retrieveUserPage(pageDTO, userQueryDTO);
        List<User> records = userPages.getRecords();
        BeanUtil.copyProperties(userPages, pageVO);
        pageVO.setList(BeanUtil.copyToList(records, UserDetailVO.class));

        return pageVO;

    }

    public ServerResponseEntity<String> freezeUser(Long userId) {
        // TODO - 只有平台管理员才能冻结用户, 且不能冻结自己，平台管理员要注意权限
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
        // TODO - 只有平台管理员才能冻结用户, 且不能冻结自己，平台管理员要注意权限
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
            throw new TutorHeroesException("无权限删除用户");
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

        User user = new User();
        user.setId(AuthUserContext.get().getId());
        user.setEmail(email);
        userAccess.updateUserById(user);
        return ServerResponseEntity.success("修改成功");
    }

    public ServerResponseEntity<NotificationSettingVO> getNotificationSetting(Long userIdParam) {
        NotificationSetting notificationSetting = notificationSettingAccess.retrieveNotificationSetting(userIdParam);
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

    private String _generateVerificationCode() {
        return String.valueOf(new Random().nextInt(899999) + 100000);

    }

    private void _asyncSendPhoneVerificationCode(String phone, String code) {

        //TODO
    }

    private void _asyncSendEmailVerificationCode(String email, String code) {
        log.info("发送邮箱验证码：{}", code);
        threadPoolExecutor.execute(new SendEmailTask(code, email));
    }
}
