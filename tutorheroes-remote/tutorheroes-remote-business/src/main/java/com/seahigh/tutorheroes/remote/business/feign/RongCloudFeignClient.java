package com.seahigh.tutorheroes.remote.business.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import static com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX;

/**
 * @author wangyonggang
 * @date 2023/7/5
 * @description
 */
@FeignClient(value = "tutorheroes-business",contextId = "RongCloud")
public interface RongCloudFeignClient {

    @PostMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/business/im/update-offer-extension")
    ServerResponseEntity<String> updateCustomOfferExtension(@RequestParam("customOfferId") Long customOfferId,
                                                            @RequestParam("userId") Long userId,
                                                            @RequestParam("targetUserId") Long targetUserId,
                                                            @RequestParam("status") Integer status);
}
