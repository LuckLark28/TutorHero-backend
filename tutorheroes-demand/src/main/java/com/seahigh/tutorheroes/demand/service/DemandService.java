package com.seahigh.tutorheroes.demand.service;

import com.seahigh.tutorheroes.demand.access.DemandAccess;
import com.seahigh.tutorheroes.demand.model.Demand;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class DemandService {
    @Resource
    private DemandAccess demandAccess;

    public void createDemand(Demand demand) {
        demandAccess.insertDemand(demand);
    }
}
