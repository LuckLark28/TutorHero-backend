package com.seahigh.tutorheroes.demand.controller;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.demand.DTO.DemandDTO;
import com.seahigh.tutorheroes.demand.model.Demand;
import com.seahigh.tutorheroes.demand.service.DemandService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/demand")
@Slf4j
public class DemandController {
    @Resource
    private DemandService demandService;

    @GetMapping("/ping")
    public ServerResponseEntity<String> ping() {
        return ServerResponseEntity.success("demand pong");
    }

    @PostMapping("post_demand")
    public ServerResponseEntity<String> createNewDemand(@RequestBody Demand demand) {
        log.info("creating new demand {}", demand.getDescription());
        demandService.createDemand(demand);
        return ServerResponseEntity.success("OK");
    }
}
