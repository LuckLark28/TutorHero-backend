package com.seahigh.tutorheroes.user.listener;

import com.seahigh.tutorheroes.common.rocketmq.constant.RocketMQConstant;
import com.seahigh.tutorheroes.common.utils.AlertWebHookUtils;
import com.seahigh.tutorheroes.common.utils.EmailUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RocketMQMessageListener(topic = RocketMQConstant.VERIFICATION_CODE_TOPIC, consumerGroup = RocketMQConstant.VERIFICATION_CODE_TOPIC)
public class VerificationCodeConsumer implements RocketMQListener<List<String>> {

    @Override
    public void onMessage(List<String> strings) {
        boolean success = EmailUtils.sendEmail(strings.get(0), "邮件", strings.get(1));
        if (!success) {
            AlertWebHookUtils.sendAlert("发送邮件失败, email: " + strings.get(0) + ", code: " + strings.get(1));
        }

    }
}
