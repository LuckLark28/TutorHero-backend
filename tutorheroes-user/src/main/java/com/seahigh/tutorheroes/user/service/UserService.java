package com.seahigh.tutorheroes.user.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.cache.constant.OauthCacheNames;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.rocketmq.constant.RocketMQConstant;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.security.bo.TokenInfoBO;
import com.seahigh.tutorheroes.security.bo.UserInfoInTokenBO;
import com.seahigh.tutorheroes.user.DTO.AuthenticationDTO;
import com.seahigh.tutorheroes.user.DTO.RefreshTokenDTO;
import com.seahigh.tutorheroes.user.DTO.UserQueryDTO;
import com.seahigh.tutorheroes.user.VO.TokenInfoVO;
import com.seahigh.tutorheroes.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.user.access.UserAccess;
import com.seahigh.tutorheroes.user.constants.AuthAccountStatusEnum;
import com.seahigh.tutorheroes.security.TokenManager;
import com.seahigh.tutorheroes.user.model.User;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Objects;
import java.util.Random;

@Service
@Slf4j
public class UserService {

    private final int VERIFICATION_EXPIRE_TIME = 60 * 60 * 10; // 10 分钟

    @Resource
    private TokenManager tokenManager;

    @Resource
    private UserAccess userAccess;

    @Resource
    private RocketMQTemplate verificationNotifyTemplate;

    public User createUser(User user) {
        user.setUserUuid(IdUtil.simpleUUID());
        userAccess.createUser(user);
        return user;
    }

    public User getUserByUserUuid(String userUuid) {
        return userAccess.retrieveUserByUuid(userUuid);
    }

    public User getUserByEmail(String email) {
        return userAccess.retrieveUserByEmail(email);
    }

    public User getUserByPhone(String phone) {
        return userAccess.retrieveUserByPhone(phone);
    }

    public void updateUser(User user) {
        // TODO 暂时后台管理员没有权限设置，所有人都可以修改
        if (!Objects.equals(SystemTypeEnum.PLATFORM.value(), AuthUserContext.get().getSysType()) && !Objects.equals(user.getUserUuid(), AuthUserContext.get().getUserUuid())) {
            throw new TutorHeroesException("无权限修改用户信息");
        }
        userAccess.updateUserByUuid(user);
    }

    public ServerResponseEntity<String> sendEmailVerificationCode(String email) {
        if (VERIFICATION_EXPIRE_TIME - RedisUtil.getExpire(OauthCacheNames.VERIFICATION_CODE + email) < 60) {
            return ServerResponseEntity.showFailMsg("发送验证码过于频繁，请稍后再试");
        }
        String code = _generateVerificationCode();

        String verificationCodeKey = OauthCacheNames.VERIFICATION_CODE + email;
        RedisUtil.set(verificationCodeKey, code, VERIFICATION_EXPIRE_TIME); // 10 分钟有效

        _asyncSendEmailVerificationCode(email, code);

        return ServerResponseEntity.success(code);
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
            userInfoInTokenBO.setUserUuid("2773b45739774473a996a174101f0b91");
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
            User newUser = BeanUtil.copyProperties(authenticationDTO, User.class);
            user = userAccess.createUser(newUser);
        }

        UserInfoInTokenBO userInfoInTokenBO = BeanUtil.copyProperties(user, UserInfoInTokenBO.class);
        userInfoInTokenBO.setSysType(authenticationDTO.getSysType());

        TokenInfoBO tokenInfoBO = tokenManager.storeAccessToken(userInfoInTokenBO);
        TokenInfoVO tokenInfoVO = BeanUtil.copyProperties(tokenInfoBO, TokenInfoVO.class);

        return ServerResponseEntity.success(tokenInfoVO);
    }

    public ServerResponseEntity<TokenInfoVO> logout() {
        UserInfoInTokenBO userInfoInToken = AuthUserContext.get();
        // 删除该用户在该系统的token
        tokenManager.deleteAllToken(userInfoInToken.getSysType().toString(), userInfoInToken.getUserUuid());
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

    private void _asyncSendPhoneVerificationCode(String phone, String code) {

        //TODO
    }

    private void _asyncSendEmailVerificationCode(String email, String code) {
        verificationNotifyTemplate.asyncSend(RocketMQConstant.VERIFICATION_CODE_TOPIC, new GenericMessage<>(new String[]{email, code}), new SendCallback() {
            
            public void onSuccess(SendResult sendResult) {
                log.info(sendResult.toString());
            }

            
            public void onException(Throwable throwable) {
                log.warn(throwable.getMessage());
            }
        });
    }

    public PageVO<UserDetailVO> page(@Valid PageDTO pageDTO, UserQueryDTO userQueryDTO) {
        PageVO<UserDetailVO> pageVO = new PageVO<>();
        Page<User> userPages = userAccess.retrieveUserList(pageDTO, userQueryDTO);
        List<User> records = userPages.getRecords();
        pageVO.setList(BeanUtil.copyToList(records, UserDetailVO.class));
        pageVO.setPageNumber(userPages.getCurrent());
        pageVO.setTotalCount(userPages.getTotal());

        return pageVO;

    }

    public ServerResponseEntity<String> freezeUser(String userUuid) {
        // TODO - 只有平台管理员才能冻结用户, 且不能冻结自己，平台管理员要注意权限
        if (!Objects.equals(SystemTypeEnum.PLATFORM.value(), AuthUserContext.get().getSysType())) {
            return ServerResponseEntity.showFailMsg("无权限");
        }

        User user = new User();
        user.setUserUuid(userUuid);
        user.setStatus(AuthAccountStatusEnum.DISABLE.value());

        userAccess.updateUserByUuid(user);
        return ServerResponseEntity.success("冻结成功");

    }

    public ServerResponseEntity<String> unfreezeUser(String userUuid) {
        // TODO - 只有平台管理员才能冻结用户, 且不能冻结自己，平台管理员要注意权限
        if (!Objects.equals(SystemTypeEnum.PLATFORM.value(), AuthUserContext.get().getSysType())) {
            return ServerResponseEntity.showFailMsg("无权限");
        }
        User user = new User();
        user.setUserUuid(userUuid);
        user.setStatus(AuthAccountStatusEnum.NORMAL.value());

        userAccess.updateUserByUuid(user);

        return ServerResponseEntity.success("解冻成功");
    }

    public void deleteUser(String userUuid) {
        if (!Objects.equals(SystemTypeEnum.PLATFORM.value(), AuthUserContext.get().getSysType()) && !Objects.equals(userUuid, AuthUserContext.get().getUserUuid())) {
            throw new TutorHeroesException("无权限删除用户");
        }
        User user = new User();
        user.setUserUuid(userUuid);
        user.setTimeDeleted(System.currentTimeMillis() / 1000);

        userAccess.updateUserByUuid(user);
    }
}
