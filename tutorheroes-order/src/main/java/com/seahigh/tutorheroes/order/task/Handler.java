package com.seahigh.tutorheroes.order.task;

import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.order.VO.CustomOfferVO;
import com.seahigh.tutorheroes.order.constant.CustomOfferStatusEnum;
import com.seahigh.tutorheroes.order.service.CustomOfferService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Set;

/**
 * @author wangyonggang
 * @date 2023/5/22
 * @description
 */
@Component
@Slf4j
public class Handler {
    @Resource
    private CustomOfferService customOfferService;

    @Scheduled(cron = "0 0/10 * * * ?")
    public void offerTimeout() {
        log.info("offerTimeout start");
        // 获取截止目前的所有超时的报价
        Set<Object> zSet = RedisUtil.popZSet(TaskEnum.OFFER_TIMEOUT.getKey(), 0L, TimeUtils.now());
        log.info("offerTimeout zSet: {}", zSet);
        if (!zSet.isEmpty()) {
            for (Object object : zSet) {
                Long customOfferId = Long.valueOf((String) object);
                CustomOfferVO customerOffer = customOfferService.getCustomerOffer(customOfferId);
                if (CustomOfferStatusEnum.VALID.getName().equals(customerOffer.getStatus())) {
                    customOfferService.offerTimeout(customOfferId);
                }
            }
        }
    }
}
