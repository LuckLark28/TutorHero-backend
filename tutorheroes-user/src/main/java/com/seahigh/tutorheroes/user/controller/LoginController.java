package com.seahigh.tutorheroes.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.rocketmq.constant.RocketMQConstant;
import com.seahigh.tutorheroes.common.utils.EmailUtils;
import com.seahigh.tutorheroes.common.utils.PrincipalUtil;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.security.bo.TokenInfoBO;
import com.seahigh.tutorheroes.security.bo.UserInfoInTokenBO;
import com.seahigh.tutorheroes.user.constants.AuthAccountStatusEnum;
import com.seahigh.tutorheroes.user.dto.AuthenticationDTO;
import com.seahigh.tutorheroes.user.dto.RefreshTokenDTO;
import com.seahigh.tutorheroes.user.managers.TokenManager;
import com.seahigh.tutorheroes.user.model.User;
import com.seahigh.tutorheroes.user.service.UserService;
import com.seahigh.tutorheroes.user.vo.TokenInfoVO;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Objects;
import java.util.Random;

import com.seahigh.tutorheroes.common.cache.constant.OauthCacheNames;

@RestController
@RequestMapping("/auth")
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(ServerResponseEntity.class);

    @Resource
    private TokenManager tokenManager;

    @Resource
    private UserService userService;

    @Resource
    private RocketMQTemplate verificationNotifyTemplate;

    private final int VERIFICATION_EXPIRE_TIME = 60 * 60 * 10; // 10 分钟


    /**
     * 发送验证码
     */
    @PostMapping("/sendCode")
    public ServerResponseEntity<String> sendCode(@Valid @RequestBody AuthenticationDTO authenticationDTO) {
        if (authenticationDTO.getEmail() != null) {
            if (!PrincipalUtil.isEmail(authenticationDTO.getEmail())) {
                return ServerResponseEntity.showFailMsg("发送验证码失败，邮箱格式不正确");
            }
            logger.warn(RedisUtil.getExpire(OauthCacheNames.VERIFICATION_CODE + authenticationDTO.getEmail()) + "");
            if (VERIFICATION_EXPIRE_TIME - RedisUtil.getExpire(OauthCacheNames.VERIFICATION_CODE + authenticationDTO.getEmail()) < 60) {
                return ServerResponseEntity.showFailMsg("发送验证码过于频繁，请稍后再试");
            }
        } else if (authenticationDTO.getPhone() != null) {
            if (!PrincipalUtil.isMobile(authenticationDTO.getPhone())) {
                return ServerResponseEntity.showFailMsg("发送验证码失败，手机号格式不正确");
            }
            if (RedisUtil.get(OauthCacheNames.VERIFICATION_CODE + authenticationDTO.getPhone()) != null) {
                return ServerResponseEntity.showFailMsg("发送验证码过于频繁，请稍后再试");
            }
        } else {
            throw new TutorHeroesException("发送验证码失败，邮箱或手机号不能为空");
        }

        String code = String.valueOf(new Random().nextInt(899999) + 100000);
        String verificationCodeKey = OauthCacheNames.VERIFICATION_CODE + (authenticationDTO.getPhone() == null ? authenticationDTO.getEmail() : authenticationDTO.getPhone());
        RedisUtil.set(verificationCodeKey, code, VERIFICATION_EXPIRE_TIME); // 10 分钟有效

        if (authenticationDTO.getEmail() != null) {
            _asyncSendEmailVerificationCode(authenticationDTO.getEmail(), code);
        } else if (authenticationDTO.getPhone() != null) {
            _asyncSendPhoneVerificationCode(authenticationDTO.getEmail(), code);

        }

        return ServerResponseEntity.success(code);
    }

    private void _asyncSendPhoneVerificationCode(String phone, String code) {

        //TODO
    }

    private void _asyncSendEmailVerificationCode(String email, String code) {
        verificationNotifyTemplate.asyncSend(RocketMQConstant.VERIFICATION_CODE_TOPIC, new GenericMessage<>(new String[]{email, code}), new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
                logger.info(sendResult.toString());
            }

            @Override
            public void onException(Throwable throwable) {
                logger.warn(throwable.getMessage());
            }
        });
    }

    /**
     * 通过验证码注册/登录，还要携带用户的类型，也就是用户所在的系统
     */
    @PostMapping("/login")
    public ServerResponseEntity<TokenInfoVO> login(@Valid @RequestBody AuthenticationDTO authenticationDTO) {
        User user;
        if (authenticationDTO.getEmail() != null) {
            if (!PrincipalUtil.isEmail(authenticationDTO.getEmail())) {
                throw new TutorHeroesException("登录失败，邮箱格式不正确");
            }
            // 通过邮箱登录
            user = userService.getUserByEmail(authenticationDTO.getEmail());
        } else if (authenticationDTO.getPhone() != null) {
            if (!PrincipalUtil.isMobile(authenticationDTO.getPhone())) {
                throw new TutorHeroesException("登录失败，手机号格式不正确");
            }
            // 通过手机号登录
            user = userService.getUserByPhone(authenticationDTO.getPhone());
        }  else {
            throw new TutorHeroesException("登录失败，邮箱或手机号不能为空");
        }

        if (user != null && Objects.equals(user.getStatus(), AuthAccountStatusEnum.DISABLE.value())) {
            return ServerResponseEntity.showFailMsg("用户已禁用，请联系客服");
        }

        // 校验验证码
        String code = authenticationDTO.getEmail() == null ? RedisUtil.get(authenticationDTO.getPhone()) : RedisUtil.get(authenticationDTO.getEmail());
        if (!Objects.equals(authenticationDTO.getVerificationCode(), code)) {
            return ServerResponseEntity.showFailMsg("验证码不正确");
        }

        if (user == null) {
            // 用户不存在，创建用户
            User newUser = BeanUtil.copyProperties(authenticationDTO, User.class);
            user = userService.createUser(newUser);
        }

        UserInfoInTokenBO userInfoInTokenBO = BeanUtil.copyProperties(user, UserInfoInTokenBO.class);
        userInfoInTokenBO.setSysType(authenticationDTO.getSysType());

        return ServerResponseEntity.success(tokenManager.storeAndGetVo(userInfoInTokenBO));
    }

    /**
     * 登出
     * 点击退出登陆，清除token
     */
    @PostMapping("/login_out")
    public ServerResponseEntity<TokenInfoVO> loginOut() {
        UserInfoInTokenBO userInfoInToken = AuthUserContext.get();
        // 删除该用户在该系统的token
        tokenManager.deleteAllToken(userInfoInToken.getSysType().toString(), userInfoInToken.getUserUuid());
        return ServerResponseEntity.success();
    }

    @PostMapping("/refresh")
    public ServerResponseEntity<TokenInfoVO> refreshToken(@Valid @RequestBody RefreshTokenDTO refreshTokenDTO) {
        ServerResponseEntity<TokenInfoBO> tokenInfoServerResponseEntity = tokenManager
                .refreshToken(refreshTokenDTO.getRefreshToken());
        if (!tokenInfoServerResponseEntity.isSuccess()) {
            return ServerResponseEntity.transform(tokenInfoServerResponseEntity);
        }
        return ServerResponseEntity
                .success(BeanUtil.copyProperties(tokenInfoServerResponseEntity.getData(), TokenInfoVO.class));
    }

}
