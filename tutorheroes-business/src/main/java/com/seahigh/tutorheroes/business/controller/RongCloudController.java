package com.seahigh.tutorheroes.business.controller;

import com.alibaba.cloud.commons.lang.StringUtils;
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
import javax.servlet.http.HttpServletRequest;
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
    @Resource
    private RongCloudService rongCloudService;
    @Resource
    private RongCloud rongCloud;

    @SneakyThrows
    @GetMapping("/getToken")
    public ServerResponseEntity<String> getToken(@RequestParam String userId, @RequestParam String name) {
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
        User user = rongCloud.user;
        for (Long userId : userIds) {
            UserModel userModel = new UserModel().setId(userId.toString());
            CheckOnlineResult check = user.onlineStatus.check(userModel);
            String status = check.getStatus();
            result.put(userId.toString(), "1".equals(status));
        }
        return ServerResponseEntity.success(result);
    }

    @PutMapping("/last-login")
    public ServerResponseEntity<String> updateLastLoginTime(HttpServletRequest request, @RequestParam Integer timezoneOffset) {
        String remoteAddr = getIpAddr(request);
        log.info(remoteAddr);
        return rongCloudService.updateLastLogin(AuthUserContext.get().getId(), remoteAddr, timezoneOffset);
    }

    @GetMapping("/ua/last-login")
    public ServerResponseEntity<UserChatVO> getLastLoginTime(@RequestParam Long userId) {
        return rongCloudService.getLastLogin(userId);
    }

    private String getIpAddr(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        String ip = request.getHeader("x-forwarded-for");

        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Forwarded-For");
            if (!StringUtils.isBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
                // 多次反向代理后会有多个IP值，第一个为真实IP。
                int index = ip.indexOf(',');
                if (index != -1) {
                    ip =  ip.substring(0, index);
                }
            }
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip)){
            return "127.0.0.1";
        } else {
            if(ip.equals("127.0.0.1") || ip.equalsIgnoreCase("localhost") && StringUtils.isBlank(request.getRemoteAddr())){
                ip = request.getRemoteAddr();
            }
        }
        return ip.split(",")[0];
    }
}
