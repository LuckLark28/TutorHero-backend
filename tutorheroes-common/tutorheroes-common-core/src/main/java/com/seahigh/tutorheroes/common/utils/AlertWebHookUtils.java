package com.seahigh.tutorheroes.common.utils;

import org.slf4j.Logger;

/**
 * 调用 wx 的接口，发送告警信息
 */
public class AlertWebHookUtils {
    public static void sendAlert(String msg) {
        Logger logger = org.slf4j.LoggerFactory.getLogger(AlertWebHookUtils.class);
        // TODO
        logger.error("sendAlert: " + msg);
    }
}
