package com.seahigh.tutorheroes.user.controller.web;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.PrincipalUtil;
import com.seahigh.tutorheroes.user.DTO.user.AuthenticationDTO;
import com.seahigh.tutorheroes.user.DTO.user.RefreshTokenDTO;
import com.seahigh.tutorheroes.user.VO.user.TokenInfoVO;
import com.seahigh.tutorheroes.user.service.LoginService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@RequestMapping("/ua/auth")
@Slf4j
public class LoginController {

    @Resource
    private LoginService loginService;

    /**
     * 发送验证码
     */
    @PostMapping("/sendCode")
    public ServerResponseEntity<String> sendCode(@Valid @RequestBody AuthenticationDTO authenticationDTO) {
        if (authenticationDTO.getEmail() == null && authenticationDTO.getPhone() == null) {
            return ServerResponseEntity.showFailMsg("发送验证码失败，邮箱或手机号不能为空");
        } else if (authenticationDTO.getEmail() != null && !PrincipalUtil.isEmail(authenticationDTO.getEmail())) {
            return ServerResponseEntity.showFailMsg("发送验证码失败，邮箱格式不正确");
        } else if (authenticationDTO.getPhone() != null && !PrincipalUtil.isMobile(authenticationDTO.getPhone())) {
            return ServerResponseEntity.showFailMsg("发送验证码失败，手机号格式不正确");
        }
        if (authenticationDTO.getEmail() != null) {
            return loginService.sendEmailVerificationCode(authenticationDTO.getEmail());
        } else {
            return loginService.sendPhoneVerificationCode(authenticationDTO.getPhone());
        }
    }

    /**
     * 通过验证码注册/登录，还要携带用户的类型，也就是用户所在的系统
     */
    @PostMapping("/login")
    public ServerResponseEntity<TokenInfoVO> login(@Valid @RequestBody AuthenticationDTO authenticationDTO) {
        if (authenticationDTO.getEmail() == null && authenticationDTO.getPhone() == null) {
            return ServerResponseEntity.showFailMsg("登录失败，邮箱或手机号不能为空");
        } else if (authenticationDTO.getEmail() != null && !PrincipalUtil.isEmail(authenticationDTO.getEmail())) {
            return ServerResponseEntity.showFailMsg("登录失败，邮箱格式不正确");
        } else if (authenticationDTO.getPhone() != null && !PrincipalUtil.isMobile(authenticationDTO.getPhone())) {
            return ServerResponseEntity.showFailMsg("登录失败，手机号格式不正确");
        } else if (authenticationDTO.getVerificationCode() == null) {
            return ServerResponseEntity.showFailMsg("登录失败，验证码不能为空");
        }
        return loginService.login(authenticationDTO);
    }

    /**
     * 登出
     * 点击退出登陆，清除token
     */
    @PostMapping("/logout")
    public ServerResponseEntity<TokenInfoVO> logOut() {
        return loginService.logout();
    }

    @PostMapping("/refresh")
    public ServerResponseEntity<TokenInfoVO> refreshToken(@Valid @RequestBody RefreshTokenDTO refreshTokenDTO) {
        return loginService.refreshToken(refreshTokenDTO);
    }

}
