package com.seahigh.tutorheroes.order.access.demand;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.database.util.PageUtil;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.order.DTO.demand.DemandQueryDTO;
import com.seahigh.tutorheroes.order.access.mapper.demand.DemandMapper;
import com.seahigh.tutorheroes.remote.order.constant.DemandStatusEnum;
import com.seahigh.tutorheroes.remote.order.model.Demand;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
@Slf4j
public class DemandAccess {
    @Resource
    private DemandMapper demandMapper;

    private final PageUtil<Demand, DemandQueryDTO> pageUtil = new PageUtil<>();

    private final BaseQueryWrapperFactory<Demand> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    public Demand insertDemand(Demand demand) {
        demandMapper.insert(demand);
        return demand;
    }

    public Demand retrieveDemandById(Long id) { return demandMapper.selectById(id); }

    public List<Demand> retrieveDemandById(List<Long> ids) {
        return demandMapper.selectBatchIds(ids);
    }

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

    public Page<Demand> retrieveDemandPage(PageDTO pageDTO, DemandQueryDTO demandQueryDTO, Integer status) {
        Page<Demand> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());

        QueryWrapper<Demand> demandQueryWrapper = pageUtil.retrievePage(pageDTO, demandQueryDTO);
        demandQueryWrapper.eq(status != -1, "status", status);
        return demandMapper.selectPage(page, demandQueryWrapper);
    }

    public Page<Demand> retrievePublishedDemandsByUserId(PageDTO pageDTO, Long userId, Integer status) {
        Page<Demand> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());
        QueryWrapper<Demand> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq(status != -1, "status", status);
        queryWrapper.orderByDesc("time_created");
        return demandMapper.selectPage(page, queryWrapper);
    }

    public Boolean updateDemandStatus(Long demandId, DemandStatusEnum demandStatus) {
        Demand demand = new Demand();
        demand.setId(demandId);
        demand.setStatus(demandStatus.getValue());
        return demandMapper.updateById(demand) > 0;
    }
}
