package com.seahigh.tutorheroes.user.config;

import com.seahigh.tutorheroes.common.rocketmq.config.RocketMqAdapter;
import com.seahigh.tutorheroes.common.rocketmq.constant.RocketMQConstant;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

/**
 * @author FrozenWatermelon
 * @date 2021/3/30
 */
@RefreshScope
@Configuration
public class RocketMqConfig {

    @Autowired
    private RocketMqAdapter rocketMqAdapter;

    @Lazy
    @Bean(destroyMethod = "destroy")
    public RocketMQTemplate verificationNotifyTemplate() {
        return rocketMqAdapter.getTemplateByTopicName(RocketMQConstant.VERIFICATION_CODE_TOPIC);
    }


}
