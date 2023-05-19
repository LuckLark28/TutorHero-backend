package com.seahigh.tutorheroes.remote.service.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author wangyonggang
 * @date 2023/5/17
 * @description
 */
@FeignClient(value="tutorheroes-service", contextId = "service")
public interface ServiceGoodsFeignClient {
    @GetMapping(value = "/service/basic-info")
    ServerResponseEntity<ServiceGoodsBasicInfoVO> getServiceBasicInfo(@RequestParam(value = "id") Long id);
}
