package com.seahigh.tutorheroes.user.controller.backstage;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.user.DTO.UserActionQueryDTO;
import com.seahigh.tutorheroes.user.VO.UserActionVO;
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
@RestController("BackstageUserActionController")
@RequestMapping("/backstage/action")
public class UserActionController {
    @Resource
    private UserActionService userActionService;

    @GetMapping("/page")
    public ServerResponseEntity<PageVO<UserActionVO>> getUserActionsPage(@Valid PageDTO pageDTO, UserActionQueryDTO userActionQueryDTO) {
        PageVO<UserActionVO> page = userActionService.getUserActionsPage(pageDTO, userActionQueryDTO);
        return ServerResponseEntity.success(page);
    }
}
