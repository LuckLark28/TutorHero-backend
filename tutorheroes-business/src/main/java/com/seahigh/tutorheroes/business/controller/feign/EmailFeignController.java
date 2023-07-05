package com.seahigh.tutorheroes.business.controller.feign;

import cn.hutool.core.util.StrUtil;
import com.seahigh.tutorheroes.business.service.EmailService;
import com.seahigh.tutorheroes.business.util.LoadResouceFile;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.business.feign.EmailFeignClient;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.remote.user.feign.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/6/8
 * @description
 */
@RestController
@Slf4j
public class EmailFeignController implements EmailFeignClient {
    @Resource
    private EmailService emailService;
    @Resource
    private UserFeignClient userFeignClient;

    @Override
    public String sendVerificationCode(EmailDTO emailDTO) {
        log.info("in param: {}", emailDTO);

        String content = LoadResouceFile.loadResourceFileToString("verificationCode.html");
        emailDTO.setSubject("验证码: " + emailDTO.getContent());
        emailDTO.setContent(content.replace("{verificationCode}", emailDTO.getContent()));

        return emailService.sendSingleEmail(emailDTO);
    }

    @Override
    public String sendOrderDeliveredEmail(EmailDTO emailDTO) {
        String[] split = emailDTO.getContent().split("-");

        Long customerId = Long.valueOf(split[0]);
        Long tutorId = Long.valueOf(split[1]);
        Long orderId = Long.valueOf(split[2]);
        UserPublicVO userPublicVO = userFeignClient.getUserPublicInfoByUserId(tutorId);
        String nickname = userPublicVO.getNickname();

        String emailTo = userFeignClient.getUserEmailById(customerId);
        emailDTO.setEmailTo(emailTo);

        String emailHtml = LoadResouceFile.loadResourceFileToString("newDelivery.html");
        emailHtml = emailHtml.replace("{nickname}", StrUtil.format("<a href=\"https://www.tutorhero.top/chatroom?with={}\">{}</a>", tutorId, nickname));
        emailHtml = emailHtml.replace("{orderId}", StrUtil.format("<a href=\"https://www.tutorhero.top/order-detail/{}\">#{}</a>", orderId, orderId));
        emailDTO.setContent(emailHtml);
        emailDTO.setSubject("您的订单有新的交付");

        return sendSingleEmail(emailDTO);
    }

    @Override
    public String sendNewBidNotification(EmailDTO emailDTO) {
        String[] split = emailDTO.getContent().split("-");

        Long customerId = Long.valueOf(split[0]);
        Long tutorId = Long.valueOf(split[1]);
        Long demandId = Long.valueOf(split[2]);
        String money = split[3];

        UserPublicVO userPublicVO = userFeignClient.getUserPublicInfoByUserId(tutorId);
        String nickname = userPublicVO.getNickname();

        String emailTo = userFeignClient.getUserEmailById(customerId);
        emailDTO.setEmailTo(emailTo);

        String emailHtml = LoadResouceFile.loadResourceFileToString("newBid.html");
        emailHtml = emailHtml.replace("{nickname}", StrUtil.format("<a href=\"https://www.tutorhero.top/chatroom?with={}\">{}</a>", customerId, nickname));
        emailHtml = emailHtml.replace("{demandId}", StrUtil.format("<a href=\"https://www.tutorhero.top/demands/{}\">#{}</a>", demandId, demandId));
        emailHtml = emailHtml.replace("{money}", money);
        emailDTO.setContent(emailHtml);
        emailDTO.setSubject("恭喜您收到一个新的竞价信息～");

        return sendSingleEmail(emailDTO);
    }

    @Override
    public String sendOrderPaidEmail(EmailDTO emailDTO) {
        log.info("in param: {}", emailDTO);
        String[] split = emailDTO.getContent().split("-");
        Long customerId = Long.valueOf(split[0]);
        Long tutorId = Long.valueOf(split[1]);
        Long orderId = Long.valueOf(split[2]);
        String money = split[3];

        UserPublicVO userPublicVO = userFeignClient.getUserPublicInfoByUserId(customerId);
        String nickname = userPublicVO.getNickname();

        String emailTo = userFeignClient.getUserEmailById(tutorId);
        emailDTO.setEmailTo(emailTo);

        String emailHtml = LoadResouceFile.loadResourceFileToString("orderPaid.html");
        emailHtml = emailHtml.replace("{nickname}", StrUtil.format("<a href=\"https://www.tutorhero.top/chatroom?with={}\">{}</a>", customerId, nickname));
        emailHtml = emailHtml.replace("{orderId}", StrUtil.format("<a href=\"https://www.tutorhero.top/order-detail/{}\">#{}</a>", orderId, orderId));
        emailHtml = emailHtml.replace("{money}", money);
        emailDTO.setContent(emailHtml);
        emailDTO.setSubject("恭喜您成交一个新订单～");

        return sendSingleEmail(emailDTO);
    }

    /**
     * <a href="https://help.aliyun.com/document_detail/29459.html?spm=a2c4g.29458.0.0.378d41faJMFOA5">API 文档</a>
     * @param emailDTO 邮件信息
     * @return 发送结果
     */
    @Override
    public String sendSingleEmail(EmailDTO emailDTO) {
        return emailService.sendSingleEmail(emailDTO);
    }
}
