package com.seahigh.tutorheroes.business.controller.feign;

import com.seahigh.tutorheroes.business.config.WebhookConfig;
import com.seahigh.tutorheroes.business.service.WechatWebhookService;
import com.seahigh.tutorheroes.remote.business.DTO.ServiceGoodsNotificationDTO;
import com.seahigh.tutorheroes.remote.business.constant.WechatRobotEnum;
import com.seahigh.tutorheroes.remote.business.feign.WechatRobotClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/6/14
 * @description
 */
@RestController
@Slf4j
public class WechatRobotFeignController implements WechatRobotClient {
    @Resource
    private WechatWebhookService wechatWebhookService;
    @Resource
    private WebhookConfig webhookConfig;

    public String sendWechatNotify(WechatRobotEnum wechatRobotEnum, String content) {
//        switch (wechatRobotEnum) {
//            case NEW_GOODS_ROBOT:
//                return wechatWebhookService.sendNewGoodsMessage(content);
//        }
        return "Invalid wechatRobotEnum";
    }

    @Override
    public String sendNewGoodsAuditMessage(ServiceGoodsNotificationDTO serviceGoodsNotificationDTO) {
        if (webhookConfig.getEnabled()) {
            return wechatWebhookService.sendNewGoodsMessage(serviceGoodsNotificationDTO);
        }
        return "";
    }
}
