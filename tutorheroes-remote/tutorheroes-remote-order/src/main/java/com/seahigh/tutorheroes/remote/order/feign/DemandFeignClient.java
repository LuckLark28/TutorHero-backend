package com.seahigh.tutorheroes.remote.order.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.order.model.Demand;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import static com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX;

/**
 * @author wangyonggang
 * @date 2023/6/30
 * @description
 */
@FeignClient(value = "tutorheroes-order",contextId = "demand")
public interface DemandFeignClient {

    @GetMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/demand")
    ServerResponseEntity<Demand> getDemand(@RequestParam(value = "demandId") Long demandId);

    @PutMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/demand/paid")
    ServerResponseEntity<String> updateDemandPaid(@RequestParam(value = "demandId") Long demandId);
}
