package com.seahigh.tutorheroes.user.controller.web;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.IpHelper;
import com.seahigh.tutorheroes.user.DTO.UserActionDTO;
import com.seahigh.tutorheroes.user.model.UserAction;
import com.seahigh.tutorheroes.user.service.UserActionService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author wangyonggang
 * @date 2023/8/1
 * @description
 */
@RestController
@RequestMapping("/ua/action")
public class UserActionController {
    @Resource
    private UserActionService userActionService;

    @PostMapping
    public ServerResponseEntity<Void> newAction(@Valid @RequestBody UserActionDTO userActionDTO) {
        userActionService.createNewUserAction(userActionDTO);
        return ServerResponseEntity.success();
    }
}
