package com.seahigh.tutorheroes.order.controller.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.service.demand.DemandService;
import com.seahigh.tutorheroes.remote.order.feign.DemandFeignClient;
import com.seahigh.tutorheroes.remote.order.model.Demand;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/6/30
 * @description
 */
@RestController
public class DemandFeignController implements DemandFeignClient {
    @Resource
    private DemandService demandService;

    @Override
    public ServerResponseEntity<Demand> getDemand(Long demandId) {
        return ServerResponseEntity.success(demandService.getDemandModel(demandId));
    }

    @Override
    public ServerResponseEntity<String> updateDemandPaid(Long demandId) {
        demandService.updateDemandPaid(demandId);
        return ServerResponseEntity.success("OK");
    }
}
