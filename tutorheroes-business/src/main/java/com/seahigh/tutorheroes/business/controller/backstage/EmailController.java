package com.seahigh.tutorheroes.business.controller.backstage;

import com.seahigh.tutorheroes.business.service.EmailService;
import com.seahigh.tutorheroes.business.util.LoadResouceFile;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.remote.user.feign.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/7/29
 * @description
 */
@RestController("BackstageEmailController")
@Slf4j
@RequestMapping("/backstage")
public class EmailController {
    @Resource
    private EmailService emailService;
    @Resource
    private UserFeignClient userFeignClient;

    @PostMapping("/email")
    public ServerResponseEntity<String> sendEmail(@RequestParam String content, @RequestParam Long userId) {
        String email = userFeignClient.getUserEmailById(userId);
        EmailDTO emailDTO = new EmailDTO();
        String emailHtml = LoadResouceFile.loadResourceFileToString("officialMessage.html");
        emailHtml = emailHtml.replace("{message}", content);
        emailDTO.setEmailTo(email);
        emailDTO.setContent(emailHtml);
        emailDTO.setSubject("TutorHero 官方通知");
        emailService.sendSingleEmail(emailDTO);
        return ServerResponseEntity.success("OK");
    }

}
