package com.seahigh.tutorheroes.business.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @author wangyonggang
 * @date 2023/6/14
 * @description
 */
@Configuration
@Data
public class WebhookConfig {

    @Value("${webhook.wechat.new-goods}")
    private String newGoodsRobotHook;

    @Value("${webhook.wechat.new-demand}")
    private String newDemandRobotHook;

    @Value("${webhook.enabled}")
    private Boolean enabled;
//    @Value("${webhook.wechat}")
//    private String accessKey;

}
