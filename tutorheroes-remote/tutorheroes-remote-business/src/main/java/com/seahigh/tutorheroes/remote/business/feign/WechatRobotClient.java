package com.seahigh.tutorheroes.remote.business.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.business.DTO.NewDemandWebhookNotifyDTO;
import com.seahigh.tutorheroes.remote.business.DTO.ServiceGoodsNotificationDTO;
import com.seahigh.tutorheroes.remote.business.constant.WechatRobotEnum;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;

import static com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX;

/**
 * @author wangyonggang
 * @date 2023/6/14
 * @description
 */
@FeignClient(value = "tutorheroes-business",contextId = "wechat-robot")
public interface WechatRobotClient {
//    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/wechat-notify")
//    String sendWechatNotify(WechatRobotEnum wechatRobotEnum, String content);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/new-goods-audit")
    ServerResponseEntity<Void> sendNewGoodsAuditMessage(@Valid @RequestBody ServiceGoodsNotificationDTO serviceGoodsNotificationDTO);

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/wechat-robot/new-demand")
    ServerResponseEntity<Void> sendNewDemandMessage(@Valid @RequestBody NewDemandWebhookNotifyDTO newDemandWebhookNotifyDTO);

}
