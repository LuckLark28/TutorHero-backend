package com.seahigh.tutorheroes.user.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.RandomUtil;
import com.seahigh.tutorheroes.common.cache.constant.OauthCacheNames;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.EnglishNameGenerator;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.business.DTO.SmsDTO;
import com.seahigh.tutorheroes.remote.business.feign.EmailFeignClient;
import com.seahigh.tutorheroes.remote.business.feign.SMSFeignClient;
import com.seahigh.tutorheroes.remote.payment.feign.WalletFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.security.VO.TokenInfoVO;
import com.seahigh.tutorheroes.security.bo.TokenInfoBO;
import com.seahigh.tutorheroes.security.bo.UserInfoInTokenBO;
import com.seahigh.tutorheroes.user.DTO.user.AuthenticationDTO;
import com.seahigh.tutorheroes.user.DTO.user.RefreshTokenDTO;
import com.seahigh.tutorheroes.user.access.user.NotificationSettingAccess;
import com.seahigh.tutorheroes.user.access.user.UserAccess;
import com.seahigh.tutorheroes.user.constants.AuthAccountStatusEnum;
import com.seahigh.tutorheroes.security.TokenManager;
import com.seahigh.tutorheroes.user.model.user.User;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Random;

/**
 * @author wangyonggang
 * @date 2023/5/20
 * @description
 */
@Slf4j
@Service
public class LoginService {
    private final int VERIFICATION_EXPIRE_TIME = 60 * 60 * 10; // 10 分钟
    @Resource
    private TokenManager tokenManager;
    @Resource
    private UserAccess userAccess;
    @Resource
    private NotificationSettingAccess notificationSettingAccess;
    @Resource
    private EmailFeignClient emailFeignClient;
    @Resource
    private SMSFeignClient smsFeignClient;
    @Resource
    private WalletFeignClient walletFeignClient;

//    private static final String[] getDefaultAvatars = new String[] {
//            "https://oss.tutorhero.top/static/defaultAvatar/%E6%B5%B7%E8%B1%9A.svg",
//            "https://oss.tutorhero.top/static/defaultAvatar/%E7%8B%97.svg",
//            "https://oss.tutorhero.top/static/defaultAvatar/%E9%B2%A8%E9%B1%BC.svg",
//            "https://oss.tutorhero.top/static/defaultAvatar/%E9%B8%9F.svg"
//    };

    public ServerResponseEntity<String> sendEmailVerificationCode(String email) {
        if (VERIFICATION_EXPIRE_TIME - RedisUtil.getExpire(OauthCacheNames.VERIFICATION_CODE + email) < 60) {
            return ServerResponseEntity.showFailMsg("发送验证码过于频繁，请稍后再试");
        }
        String code = _generateVerificationCode();

        String verificationCodeKey = OauthCacheNames.VERIFICATION_CODE + email;
        RedisUtil.set(verificationCodeKey, code, VERIFICATION_EXPIRE_TIME); // 10 分钟有效
        if (!email.contains("tutorhero.top")) {
            _asyncSendEmailVerificationCode(email, code);
        }

        log.info("发送邮箱验证码：{}", code);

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

        return ServerResponseEntity.success("验证码发送成功");
    }

    @GlobalTransactional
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

    private String _generateVerificationCode() {
        return String.valueOf(new Random().nextInt(899999) + 100000);
    }

    private void _asyncSendPhoneVerificationCode(String phoneNumber, String code) {
        log.info("发送手机验证码：{}", code);
        SmsDTO smsDTO = new SmsDTO();
        smsDTO.setPhoneNumber(phoneNumber);
        smsDTO.setCode(code);
        smsFeignClient.sendVerificationCode(smsDTO);
    }

    private void _asyncSendEmailVerificationCode(String emailTo, String code) {
        EmailDTO emailDTO = new EmailDTO();
        emailDTO.setEmailTo(emailTo);
        emailDTO.setSubject("验证码");
        emailDTO.setContent(code);
        emailFeignClient.sendVerificationCode(emailDTO);
    }

    public User _createNewUser(User newUser) {
        log.info("创建新用户：{}", newUser);
        newUser.setNickname(String.format("TutorHero_%s", EnglishNameGenerator.generate()));
//        newUser.setAvatar(RandomUtil.randomEle(getDefaultAvatars));
        User user = userAccess.createUser(newUser);
        notificationSettingAccess.insertNotificationSetting(user.getId());
        walletFeignClient.createWalletAccount(user.getId());
        return user;
    }
}
