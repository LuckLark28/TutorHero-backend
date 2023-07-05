package com.seahigh.tutorheroes.business.controller.feign;

import com.seahigh.tutorheroes.business.service.RongCloudService;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.business.feign.RongCloudFeignClient;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/7/5
 * @description
 */
@RestController
public class RongCloudFeignController implements RongCloudFeignClient {
    @Resource
    private RongCloudService rongCloudService;

    @Override
    public ServerResponseEntity<String> updateCustomOfferExtension(Long customOfferId, Long userId, Long targetUserId, Integer status) {
        rongCloudService.updateCustomOfferExtension(customOfferId, userId, targetUserId, status);
        return ServerResponseEntity.success("OK");
    }
}
