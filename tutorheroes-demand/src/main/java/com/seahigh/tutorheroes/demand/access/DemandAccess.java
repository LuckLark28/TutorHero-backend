package com.seahigh.tutorheroes.demand.access;

import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.demand.access.mapper.DemandMapper;
import com.seahigh.tutorheroes.demand.model.Demand;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

@Repository
@Slf4j
public class DemandAccess {
    @Resource
    private DemandMapper demandMapper;

    public Demand insertDemand(Demand demand) {
        demandMapper.insert(demand);
        return demand;
    }

    public Demand retrieveDemandById(Long id) { return demandMapper.selectById(id); }

    public void updateDemandById(Demand demand) {
        if (demand.getId() == null) return;
        demandMapper.updateById(demand);
    }

    public void deleteDemandById(Long id) {
        Demand demand = new Demand();
        demand.setTimeDeleted(TimeUtils.now());
        demand.setId(id);
        log.info("deleteDemand: {}", demand);
        demandMapper.updateById(demand);
    }
}
