package com.seahigh.tutorheroes.oss.controller;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import io.rong.RongCloud;
import io.rong.methods.user.User;
import io.rong.models.response.TokenResult;
import io.rong.models.user.UserModel;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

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
}
