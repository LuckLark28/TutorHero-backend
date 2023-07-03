package com.seahigh.tutorheroes.user.controller.backstage;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.user.DTO.UserQueryDTO;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.user.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author wangyonggang
 * @date 2023/5/20
 * @description
 */
@RestController("backstageUserController")
@RequestMapping("/backstage")
public class UserController {

    @Resource
    private UserService userService;

    @GetMapping("/user-page")
    public ServerResponseEntity<PageVO<UserDetailVO>> getUserPage(@Valid PageDTO pageDTO, UserQueryDTO userQueryDTO) {
        return ServerResponseEntity.success(userService.getUserPage(pageDTO, userQueryDTO));
    }

    @PostMapping("/freeze")
    public ServerResponseEntity<String> freezeUser(@RequestBody Long userId) {
        userService.freezeUser(userId);
        return ServerResponseEntity.success("OK");
    }

    @PostMapping("/unfreeze")
    public ServerResponseEntity<String> unfreezeUser(@RequestBody Long userId) {
        userService.unfreezeUser(userId);
        return ServerResponseEntity.success("OK");
    }
}
