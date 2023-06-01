package com.seahigh.tutorheroes.payment.task;

import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.payment.service.AlipayService;
import org.springframework.scheduling.annotation.Scheduled;

import javax.annotation.Resource;
import java.util.Set;

/**
 * @author wangyonggang
 * @date 2023/5/19
 * @description
 */
public class Handler {

    @Resource
    private AlipayService alipayService;

    @Scheduled(cron = "/60 0 0 * * ?")
    public void handler() {
        Set<Object> zSet = RedisUtil.getZSet(TaskEnum.ALIPAY_CHECK.getKey(), 0L, System.currentTimeMillis());
        if (!zSet.isEmpty()) {
            for (Object object : zSet) {
//                alipayService.
            }
        }
    }


}
