package com.seahigh.tutorheroes.business.controller;

import com.seahigh.tutorheroes.business.VO.UserChatVO;
import com.seahigh.tutorheroes.business.service.RongCloudService;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.security.AuthUserContext;
import io.rong.RongCloud;
import io.rong.methods.user.User;
import io.rong.models.response.CheckOnlineResult;
import io.rong.models.response.TokenResult;
import io.rong.models.user.UserModel;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.ServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author wangyonggang
 * @date 2023/5/3
 * @description 融云 IM 的服务
 */
@RestController
@RequestMapping("/im")
@Slf4j
public class RongCloudController {
    private static final String appKey = "82hegw5u86nxx";
    private static final String appSecret = "h1XVNKiaVoXw";

    @Resource
    private RongCloudService rongCloudService;

    @SneakyThrows
    @GetMapping("/getToken")
    public ServerResponseEntity<String> getToken(@RequestParam String userId, @RequestParam String name) {
        RongCloud rongCloud = RongCloud.getInstance(appKey, appSecret);
        User user = rongCloud.user;

        UserModel userModel = new UserModel()
                .setId(userId)
                .setName(name);
        TokenResult result = user.register(userModel);
        System.out.println("getToken:  " + result.toString());
        return ServerResponseEntity.success(result.getToken());
    }

    /**
     * 获取用户在线状态
     * @param userIds 用户的 id
     * @return 用户ID : 在线 true，不在线 false
     */
    @SneakyThrows
    @GetMapping("/online_status")
    public ServerResponseEntity<Map<String, Boolean>> getOnlineStatus(@RequestParam List<Long> userIds) {
        Map<String, Boolean> result = new HashMap<>();
        RongCloud rongCloud = RongCloud.getInstance(appKey, appSecret);
        User user = rongCloud.user;
        for (Long userId : userIds) {
            UserModel userModel = new UserModel().setId(userId.toString());
            CheckOnlineResult check = user.onlineStatus.check(userModel);
            String status = check.getStatus();
            result.put(userId.toString(), "1".equals(status));
        }
        return ServerResponseEntity.success(result);
    }

    @GetMapping("/user-chat-info")
    public ServerResponseEntity<UserChatVO> getUserChatInfo(@RequestParam Long userId) {
        return rongCloudService.getUserChat(userId);
    }

    @PutMapping("/last-login")
    public ServerResponseEntity<String> updateLastLoginTime(ServletRequest request, @RequestParam Integer timezoneOffset) {
        String remoteAddr = request.getRemoteAddr();
        log.info(remoteAddr);
        return rongCloudService.updateLastLogin(AuthUserContext.get().getId(), remoteAddr, timezoneOffset);
    }

    @GetMapping("/last-login")
    public ServerResponseEntity<UserChatVO> getLastLoginTime(@RequestParam Long userId) {
        return rongCloudService.getLastLogin(userId);
    }
}
