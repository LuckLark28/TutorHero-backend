package com.seahigh.tutorheroes.business.service;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.business.VO.UserChatVO;
import com.seahigh.tutorheroes.business.access.UserChatAccess;
import com.seahigh.tutorheroes.business.config.IP2RegionConfig;
import com.seahigh.tutorheroes.business.model.UserChat;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.remote.user.feign.UserFeignClient;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.lionsoul.ip2region.xdb.Searcher;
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
    @Resource
    private IP2RegionConfig ip2RegionConfig;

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
            UserPublicVO userData = userFeignClient.getUserPublicInfoByUserId(userId);
            if (userData == null) {
                return ServerResponseEntity.showFailMsg("用户不存在");
            }
            userChat = new UserChat();
            userChat.setId(userId);
            userChatAccess.create(userChat);
        }
        return ServerResponseEntity.success(BeanUtil.copyProperties(userChat, UserChatVO.class));
    }

    public ServerResponseEntity<String> updateLastLogin(Long userId, String remoteAddr, Integer timeZoneOffset) {
        log.info("更新用户 {} 最后登录时间", userId);
        UserChat userChat = userChatAccess.retrieveUserChatById(userId);
        if (userChat == null) {
            UserChat toSave = new UserChat();
            toSave.setId(userId);
            toSave.setLastLoginIp(remoteAddr);
            toSave.setLastLoginTime(TimeUtils.now());
            toSave.setTimezoneOffset(timeZoneOffset);
            userChatAccess.create(toSave);
        } else {
            userChatAccess.updateLastLoginTime(userId, TimeUtils.now(), remoteAddr, timeZoneOffset);
        }
        return ServerResponseEntity.success("更新成功");
    }

    public ServerResponseEntity<UserChatVO> getLastLogin(Long userId) {
        UserChat userChat = userChatAccess.retrieveUserChatById(userId);
        UserChatVO userChatVO = BeanUtil.copyProperties(userChat, UserChatVO.class);
        userChatVO.setCountry(_getCountry(userChat.getLastLoginIp()));
        return ServerResponseEntity.success(userChatVO);
    }

    @SneakyThrows
    private String _getCountry(String ip) {
        Searcher searcher;
        searcher = Searcher.newWithFileOnly(ip2RegionConfig.getDbPath());
        String region = searcher.search(ip);
        searcher.close();
        log.info(region);
        return region.split("\\|")[0];
    }
}
