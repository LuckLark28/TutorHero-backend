package com.seahigh.tutorheroes.business.controller.feign;

import cn.hutool.core.util.StrUtil;
import com.seahigh.tutorheroes.business.service.EmailService;
import com.seahigh.tutorheroes.business.util.LoadResouceFile;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.business.DTO.emailNotification.DemandInvitationDTO;
import com.seahigh.tutorheroes.remote.business.feign.EmailFeignClient;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.remote.user.feign.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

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
    public ServerResponseEntity<String> sendNewDemandEmail(DemandInvitationDTO newDemandDTO) {
        log.info("in param: {}", newDemandDTO);

        List<Long> toList = newDemandDTO.getToList();
        if (toList.size() == 0) {
            return ServerResponseEntity.success("OK");
        }
        List<UserDetailVO> userDetailInfosByIds = userFeignClient.getUserDetailInfosByIds(toList);
        log.info("userDetailInfosByIds: {}", userDetailInfosByIds);

        String emailHtml = LoadResouceFile.loadResourceFileToString("demandInvitation.html");
        emailHtml = emailHtml.replace("{businessType}", newDemandDTO.getBusinessType());
        emailHtml = emailHtml.replace("{courseCategoryName}", newDemandDTO.getCourseCategoryName());
        emailHtml = emailHtml.replace("{demandDetail}", newDemandDTO.getDemandDetail());
        emailHtml = emailHtml.replace("{demandId}", StrUtil.format("<a href=\"https://www.tutorhero.top/demands/{}\">点击这里</a>", newDemandDTO.getDemandId()));

        for (UserDetailVO userDetailVO : userDetailInfosByIds) {
            EmailDTO emailDTO = new EmailDTO();
            emailDTO.setEmailTo(userDetailVO.getEmail());
            emailDTO.setSubject("新的需求邀请");
            emailDTO.setContent(emailHtml);
            sendSingleEmail(emailDTO);
        }

        return ServerResponseEntity.success("OK");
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
        log.info("in param: {}", emailDTO);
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

    @Override
    public ServerResponseEntity<String> sendOrderFinishEmail(EmailDTO emailDTO) {
        log.info("in param: {}", emailDTO);

        String[] split = emailDTO.getContent().split("-");
        Long tutorId = Long.valueOf(split[0]);
        Long orderId = Long.valueOf(split[1]);
        String money = split[2];

        String emailTo = userFeignClient.getUserEmailById(tutorId);
        emailDTO.setEmailTo(emailTo);
        emailDTO.setSubject("客户已确认交付，订单完成～");

        String emailHtml = LoadResouceFile.loadResourceFileToString("orderFinish.html");
        emailHtml = emailHtml.replace("{orderId}", StrUtil.format("<a href=\"https://www.tutorhero.top/order-detail/{}\">#{}</a>", orderId, orderId));
        emailHtml = emailHtml.replace("{money}", money);
        emailDTO.setContent(emailHtml);

        sendSingleEmail(emailDTO);
        return ServerResponseEntity.success("OK");
    }

    @Override
    public ServerResponseEntity<String> sendAfterCoolingOffEmail(EmailDTO emailDTO) {
        log.info("in param: {}", emailDTO);

        String[] split = emailDTO.getContent().split("-");
        Long tutorId = Long.valueOf(split[0]);
        String money = split[1];

        String emailTo = userFeignClient.getUserEmailById(tutorId);
        emailDTO.setEmailTo(emailTo);
        emailDTO.setSubject("冷静期金额已到账～");

        String emailHtml = LoadResouceFile.loadResourceFileToString("afterCoolingOff.html");
        emailHtml = emailHtml.replace("{money}", money);
        emailDTO.setContent(emailHtml);

        sendSingleEmail(emailDTO);
        return ServerResponseEntity.success("OK");
    }

    @Override
    public ServerResponseEntity<String> sendWithdrawSuccessEmail(EmailDTO emailDTO) {
        log.info("in param: {}", emailDTO);
        String[] split = emailDTO.getContent().split("-");
        Long tutorId = Long.valueOf(split[0]);
        String money = split[1];

        String emailTo = userFeignClient.getUserEmailById(tutorId);
        emailDTO.setEmailTo(emailTo);
        emailDTO.setSubject("你的提现已到账～");

        String emailHtml = LoadResouceFile.loadResourceFileToString("withdrawSuccess.html");
        emailHtml = emailHtml.replace("{money}", money);
        emailDTO.setContent(emailHtml);

        sendSingleEmail(emailDTO);
        return ServerResponseEntity.success("OK");
    }

    @Override
    public ServerResponseEntity<String> sendOrderCancelEmail(EmailDTO emailDTO) {
        log.info("in param: {}", emailDTO);

        String[] split = emailDTO.getContent().split("-");
        Long userId = Long.valueOf(split[0]);
        Long orderId = Long.valueOf(split[1]);
        String money = split[2];

        String emailTo = userFeignClient.getUserEmailById(userId);
        emailDTO.setEmailTo(emailTo);
        emailDTO.setSubject("订单取消通知");

        String emailHtml = LoadResouceFile.loadResourceFileToString("orderCancel.html");
        emailHtml = emailHtml.replace("{orderId}", StrUtil.format("<a href=\"https://www.tutorhero.top/order-detail/{}\">#{}</a>", orderId, orderId));
        emailHtml = emailHtml.replace("{money}", money);
        emailDTO.setContent(emailHtml);

        sendSingleEmail(emailDTO);
        return ServerResponseEntity.success("OK");
    }

    @Override
    public ServerResponseEntity<String> sendOrderRevisionEmail(EmailDTO emailDTO) {
        log.info("in param: {}", emailDTO);

        String[] split = emailDTO.getContent().split("-");
        Long userId = Long.valueOf(split[0]);
        Long orderId = Long.valueOf(split[1]);

        String emailTo = userFeignClient.getUserEmailById(userId);
        emailDTO.setEmailTo(emailTo);
        emailDTO.setSubject("订单修改意见通知");

        String emailHtml = LoadResouceFile.loadResourceFileToString("orderRevision.html");
        emailHtml = emailHtml.replace("{orderId}", StrUtil.format("<a href=\"https://www.tutorhero.top/order-detail/{}\">#{}</a>", orderId, orderId));
        emailDTO.setContent(emailHtml);

        sendSingleEmail(emailDTO);
        return ServerResponseEntity.success("OK");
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
