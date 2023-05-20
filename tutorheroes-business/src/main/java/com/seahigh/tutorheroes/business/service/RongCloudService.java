package com.seahigh.tutorheroes.business.service;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.business.VO.UserChatVO;
import com.seahigh.tutorheroes.business.access.UserChatAccess;
import com.seahigh.tutorheroes.business.model.UserChat;
import com.seahigh.tutorheroes.common.cache.constant.LastLoginCacheNames;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.remote.user.feign.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/5/9
 * @description
 */
@Service
@Slf4j
public class RongCloudService {
    @Resource
    public UserChatAccess userChatAccess;

    @Resource
    private UserFeignClient userFeignClient;

    public ServerResponseEntity<UserChatVO> createUserChat(Long userId) {
        UserChat userChat = new UserChat();
        userChat.setId(userId);
        userChatAccess.create(userChat);
        return ServerResponseEntity.success(BeanUtil.copyProperties(userChat, UserChatVO.class));
    }

    public ServerResponseEntity<UserChatVO> getUserChat(Long userId) {
        UserChat userChat = userChatAccess.retrieveUserChatById(userId);
        // 用户不存在，新增用户
        if (userChat == null) {
            ServerResponseEntity<UserPublicVO> userData = userFeignClient.getUserPublicInfoByUserId(userId);
            if (!userData.isSuccess()) {
                // TODO 报警
                return ServerResponseEntity.showFailMsg("用户异常");
            }
            UserPublicVO data = userData.getData();
            if (data == null) {
                return ServerResponseEntity.showFailMsg("用户不存在");
            }
            userChat = new UserChat();
            userChat.setId(userId);
            userChatAccess.create(userChat);
        }
        return ServerResponseEntity.success(BeanUtil.copyProperties(userChat, UserChatVO.class));
    }

    public ServerResponseEntity<String> updateLastLoginTime(Long userId) {
        log.info("更新用户 {} 最后登录时间", userId);
//        userChatAccess.updateLastLoginTime(userId, TimeUtils.now());
        RedisUtil.set(LastLoginCacheNames.LAST_LOGIN + userId, TimeUtils.now(), 0);
        return ServerResponseEntity.success("更新成功");
    }

    public ServerResponseEntity<Long> getLastLoginTime(Long userId) {
        Integer lastLoginTime = RedisUtil.get(LastLoginCacheNames.LAST_LOGIN + userId);
        if (lastLoginTime == null) {
            return ServerResponseEntity.success(0L);
        }
        return ServerResponseEntity.success(Long.parseLong(lastLoginTime.toString()));
    }
}
