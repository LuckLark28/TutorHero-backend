package com.seahigh.tutorheroes.security;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.seahigh.tutorheroes.common.cache.constant.CacheNames;
import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.utils.PrincipalUtil;
import com.seahigh.tutorheroes.security.bo.TokenInfoBO;
import com.seahigh.tutorheroes.security.bo.UserInfoInTokenBO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
@RefreshScope
public class TokenManager {
    private static final Logger logger = LoggerFactory.getLogger(TokenManager.class);

    private final RedisTemplate<Object, Object> redisTemplate;

    private final RedisSerializer<Object> redisSerializer;

    private final StringRedisTemplate stringRedisTemplate;

    public TokenManager(RedisTemplate<Object, Object> redisTemplate, RedisSerializer<Object> redisSerializer, StringRedisTemplate stringRedisTemplate) {
        this.redisTemplate = redisTemplate;
        this.redisSerializer = redisSerializer;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * 将用户的部分信息存储在token中，并返回token信息
     * @param userInfoInToken 用户在token中的信息
     * @return token信息
     */
    public TokenInfoBO storeAccessToken(UserInfoInTokenBO userInfoInToken) {
        TokenInfoBO tokenInfoBO = new TokenInfoBO();
        String accessToken = IdUtil.simpleUUID();
        String refreshToken = IdUtil.simpleUUID();

        tokenInfoBO.setUserInfoInToken(userInfoInToken);
        tokenInfoBO.setExpiresIn(getExpiresIn(userInfoInToken.getSysType()));


        String accessKeyStr = getAccessKey(accessToken);
        String refreshToAccessKeyStr = getRefreshToAccessKey(refreshToken);

        // 一个用户会登陆很多次，每次登陆的token都会存在 uid_to_access里面
        // 但是每次保存都会更新这个key的时间，而key里面的token有可能会过期，过期就要移除掉
        List<String> existsAccessTokens = new ArrayList<>();
        // 新的token数据
        existsAccessTokens.add(accessToken + StrUtil.COLON + refreshToken);

        String uidToAccessKeyStr = getUidToAccessKey(getApprovalKey(userInfoInToken));
        Long size = redisTemplate.opsForSet().size(uidToAccessKeyStr);
        if (size != null && size != 0) {
            List<String> tokenInfoBoList = stringRedisTemplate.opsForSet().pop(uidToAccessKeyStr, size);
            if (tokenInfoBoList != null) {
                for (String accessTokenWithRefreshToken : tokenInfoBoList) {
                    String[] accessTokenWithRefreshTokenArr = accessTokenWithRefreshToken.split(StrUtil.COLON);
                    String accessTokenData = accessTokenWithRefreshTokenArr[0];
                    if (BooleanUtil.isTrue(stringRedisTemplate.hasKey(getAccessKey(accessTokenData)))) {
                        existsAccessTokens.add(accessTokenWithRefreshToken);
                    }
                }
            }
        }

        redisTemplate.executePipelined((RedisCallback<Object>) connection -> {

            long expiresIn = tokenInfoBO.getExpiresIn();

            byte[] uidKey = uidToAccessKeyStr.getBytes(StandardCharsets.UTF_8);
            byte[] accessKey = accessKeyStr.getBytes(StandardCharsets.UTF_8);
            byte[] refreshKey = refreshToAccessKeyStr.getBytes(StandardCharsets.UTF_8);

            for (String existsAccessToken : existsAccessTokens) {
                connection.sAdd(uidKey, existsAccessToken.getBytes(StandardCharsets.UTF_8));
            }

            // 通过uid + sysType 保存access_token，当需要禁用用户的时候，可以根据uid + sysType 禁用用户
            connection.expire(uidKey, expiresIn);

            // 通过refresh_token获取用户的access_token从而刷新token
            connection.setEx(refreshKey, expiresIn, accessToken.getBytes(StandardCharsets.UTF_8));

            // 通过access_token保存用户的uuid, isTutor, sysType
            connection.setEx(accessKey, expiresIn, Objects.requireNonNull(redisSerializer.serialize(userInfoInToken)));

            return null;
        });

        // 返回给前端是加密的token
        tokenInfoBO.setAccessToken(encryptToken(accessToken,userInfoInToken.getSysType()));
        tokenInfoBO.setRefreshToken(encryptToken(refreshToken,userInfoInToken.getSysType()));

        return tokenInfoBO;
    }

    private int getExpiresIn(int sysType) {
        // 3600秒
        int expiresIn = 3600;

        if (sysType == SystemTypeEnum.WEB.value()) {
            expiresIn = expiresIn * 24 * 30;
        } else if (sysType == SystemTypeEnum.APP.value()) {
            expiresIn = expiresIn * 24 * 30 * 2;
        } else if (sysType == SystemTypeEnum.MINI_PROGRAM.value()) {
            expiresIn = expiresIn * 24 * 30 * 2;
        } else {
            expiresIn = expiresIn * 24 * 2;
        }

        return expiresIn;
    }

    /**
     * 根据accessToken 获取用户信息
     * @param accessToken accessToken
     * @param needDecrypt 是否需要解密
     * @return 用户信息
     */
    public UserInfoInTokenBO getUserInfoByAccessToken(String accessToken, boolean needDecrypt) {
        if (StrUtil.isBlank(accessToken)) {
            return null;
        }
        String realAccessToken;
        if (needDecrypt) {
            try {
                realAccessToken = decryptToken(accessToken);
            } catch (Exception e) {
                logger.error("解密token失败", e);
                return null;
            }
        } else {
            realAccessToken = accessToken;
        }

        return (UserInfoInTokenBO) redisTemplate.opsForValue().get(getAccessKey(realAccessToken));
    }

    /**
     * 刷新token，并返回新的token
     * @param refreshToken
     * @return
     */
    public TokenInfoBO refreshToken(String refreshToken) {
        if (StrUtil.isBlank(refreshToken)) {
            return null;
        }
        String accessToken;
        String decryptToken;
        try {
            decryptToken = decryptToken(refreshToken);
            accessToken = stringRedisTemplate.opsForValue().get(getRefreshToAccessKey(decryptToken));

        } catch (Exception e) {
            logger.error("解密token失败", e);
            return null;
        }

        if (StrUtil.isBlank(accessToken)) {
            return null;
        }
        UserInfoInTokenBO userInfoByAccessToken = getUserInfoByAccessToken(accessToken, false);

        if (userInfoByAccessToken == null) {
            return null;
        }

        // 删除旧的refresh_token
        stringRedisTemplate.delete(getRefreshToAccessKey(decryptToken));
        // 删除旧的access_token
        stringRedisTemplate.delete(getAccessKey(accessToken));
        // 保存一份新的token

        return storeAccessToken(userInfoByAccessToken);
    }

    /**
     * 删除全部的token
     */
    public void deleteAllToken(String sysType, String userUuid) {
        String uidKey = getUidToAccessKey(getApprovalKey(sysType, userUuid));
        Long size = redisTemplate.opsForSet().size(uidKey);
        if (size == null || size == 0) {
            return;
        }
        List<String> tokenInfoBoList = stringRedisTemplate.opsForSet().pop(uidKey, size);

        if (CollUtil.isEmpty(tokenInfoBoList)) {
            return;
        }

        for (String accessTokenWithRefreshToken : tokenInfoBoList) {
            String[] accessTokenWithRefreshTokenArr = accessTokenWithRefreshToken.split(StrUtil.COLON);
            String accessToken = accessTokenWithRefreshTokenArr[0];
            String refreshToken = accessTokenWithRefreshTokenArr[1];
            redisTemplate.delete(getRefreshToAccessKey(refreshToken));
            redisTemplate.delete(getAccessKey(accessToken));
        }
        redisTemplate.delete(uidKey);

    }

    private static String getApprovalKey(UserInfoInTokenBO userInfoInToken) {
        return getApprovalKey(userInfoInToken.getSysType().toString(), userInfoInToken.getUserUuid());
    }

    private static String getApprovalKey(String sysType, String uuid) {
        return uuid == null?  sysType : sysType + StrUtil.COLON + uuid;
    }

    private String encryptToken(String accessToken,Integer sysType) {
        return Base64.encode(accessToken + System.currentTimeMillis() + sysType);
    }

    private String decryptToken(String data) throws TutorHeroesException {
        String decryptStr;
        String decryptToken;
        try {
            decryptStr = Base64.decodeStr(data);
            decryptToken = decryptStr.substring(0,32);
            // 创建token的时间，token使用时效性，防止攻击者通过一堆的尝试找到aes的密码，虽然aes是目前几乎最好的加密算法
            long createTokenTime = Long.parseLong(decryptStr.substring(32,45));
            // 系统类型
            int sysType = Integer.parseInt(decryptStr.substring(45));
            // token的过期时间
            int expiresIn = getExpiresIn(sysType);
            long second = 1000L;
            if (System.currentTimeMillis() - createTokenTime > expiresIn * second) {
                throw new TutorHeroesException("token 格式有误");
            }
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new TutorHeroesException("token 格式有误");
        }

        // 防止解密后的token是脚本，从而对redis进行攻击，uuid只能是数字和小写字母
        if (!PrincipalUtil.isSimpleChar(decryptToken)) {
            throw new TutorHeroesException("token 格式有误");
        }
        return decryptToken;
    }

    public String getAccessKey(String accessToken) {
        return CacheNames.ACCESS + accessToken;
    }

    public String getUidToAccessKey(String approvalKey) {
        return CacheNames.UID_TO_ACCESS + approvalKey;
    }

    public String getRefreshToAccessKey(String refreshToken) {
        return CacheNames.REFRESH_TO_ACCESS + refreshToken;
    }

//    public void updateUserInfoByUserUuidAndAppId(String userUuid, String appId, UserInfoInTokenBO userInfoInTokenBO) {
//        if (userInfoInTokenBO == null) {
//            return;
//        }
//        String uidKey = getUidToAccessKey(getApprovalKey(appId, userUuid));
//        Set<String> tokenInfoBoList = stringRedisTemplate.opsForSet().members(uidKey);
//        if (tokenInfoBoList == null || tokenInfoBoList.size() == 0) {
//            throw new TutorHeroesException(ResponseEnum.UNAUTHORIZED);
//        }
//        for (String accessTokenWithRefreshToken : tokenInfoBoList) {
//            String[] accessTokenWithRefreshTokenArr = accessTokenWithRefreshToken.split(StrUtil.COLON);
//            String accessKey = this.getAccessKey(accessTokenWithRefreshTokenArr[0]);
//            UserInfoInTokenBO oldUserInfoInTokenBO = (UserInfoInTokenBO) redisTemplate.opsForValue().get(accessKey);
//            if (oldUserInfoInTokenBO == null) {
//                continue;
//            }
//            BeanUtils.copyProperties(userInfoInTokenBO, oldUserInfoInTokenBO);
//            redisTemplate.opsForValue().set(accessKey, Objects.requireNonNull(userInfoInTokenBO),getExpiresIn(userInfoInTokenBO.getSysType()), TimeUnit.SECONDS);
//        }
//    }
}
