package com.seahigh.tutorheroes.backstage.controller.system;

import com.seahigh.tutorheroes.backstage.DTO.AccountDTO;
import com.seahigh.tutorheroes.backstage.service.AccountService;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.security.VO.TokenInfoVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/5/30
 * @description
 */
@RestController
@RequestMapping("/ua")
public class LoginController {
    @Resource
    AccountService accountService;
    @PostMapping("/login")
    public ServerResponseEntity<TokenInfoVO> login(@RequestBody AccountDTO accountDTO) {
        if (accountDTO.getEmail() == null && accountDTO.getPhone() == null) {
            return ServerResponseEntity.showFailMsg("邮箱或手机号不能同时为空");
        }
        if (accountDTO.getPassword() == null) {
            return ServerResponseEntity.showFailMsg("密码不能为空");
        }
        return accountService.login(accountDTO);
    }
}
