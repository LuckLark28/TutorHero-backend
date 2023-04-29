package com.seahigh.tutorheroes.user.asyncTasks;

import com.seahigh.tutorheroes.common.utils.AlertWebHookUtils;
import com.seahigh.tutorheroes.common.utils.EmailUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * @author wangyonggang
 * @date 2023/4/28
 * @description
 */
@Data
@AllArgsConstructor
@Slf4j
public class SendEmailTask implements Runnable {

    private String content;
    private String sendTo;

    @Override
    public void run() {
        log.info("SendEmailTask: sendTo: {}, content: {}", sendTo, content);
        boolean success = EmailUtils.sendEmail(sendTo, "邮件", content);
        if (!success) {
            AlertWebHookUtils.sendAlert(String.format("发送邮件失败, sendTo: %s, code: %s", sendTo, content));
        }
    }
}
