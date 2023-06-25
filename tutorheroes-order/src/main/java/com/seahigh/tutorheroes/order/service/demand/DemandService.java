package com.seahigh.tutorheroes.order.service.demand;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.demand.DemandDTO;
import com.seahigh.tutorheroes.order.DTO.demand.DemandQueryDTO;
import com.seahigh.tutorheroes.order.VO.demand.DemandBasicVO;
import com.seahigh.tutorheroes.order.VO.demand.DemandVO;
import com.seahigh.tutorheroes.order.access.demand.DemandAccess;
import com.seahigh.tutorheroes.order.model.demand.Demand;
import com.seahigh.tutorheroes.order.util.DemandBeanUtil;
import com.seahigh.tutorheroes.remote.service.constant.BusinessTypeConstant;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
@Slf4j
public class DemandService {
    @Resource
    private DemandAccess demandAccess;
    @Resource
    private DemandBeanUtil demandBeanUtil;

    public ServerResponseEntity<String> createDemand(DemandDTO demandDTO) {
        // TODO redis 存储每日发布需求次数，最多两次
        Demand demand = BeanUtil.copyProperties(demandDTO, Demand.class, "businessType");
        demand.setFileUrl(String.join(",", demandDTO.getFileUrl()));
        demand.setBusinessType(BusinessTypeConstant.getValueByName(demandDTO.getBusinessType()));
        demand.setUserId(AuthUserContext.get().getId());
        demandAccess.insertDemand(demand);
        return ServerResponseEntity.success(demand.getId().toString());
    }

    public ServerResponseEntity<DemandVO> getDemand(Long demandId) {
        Demand demand = demandAccess.retrieveDemandById(demandId);
        if (demand == null) {
            return ServerResponseEntity.showFailMsg("需求不存在");
        }
        return ServerResponseEntity.success(demandBeanUtil._mapModelToDemandVO(demand));
    }

    public ServerResponseEntity<PageVO<DemandVO>> getDemandsInPage(PageDTO pageDTO, DemandQueryDTO demandQueryDTO, Integer status) {
        Page<Demand> demandPage = demandAccess.retrieveDemandPage(pageDTO, demandQueryDTO, status);

        PageVO<DemandVO> pageVO = new PageVO<>();
        pageVO.setTotal(demandPage.getTotal());
        pageVO.setCurrent(demandPage.getCurrent());

        List<Demand> demands = demandPage.getRecords();
        pageVO.setList(demandBeanUtil._mapModelToDemandVO(demands));

        return ServerResponseEntity.success(pageVO);
    }

    public ServerResponseEntity<PageVO<DemandVO>> getSelfPublishedDemandInPage(PageDTO pageDTO, Long userId, Integer status) {
        Page<Demand> demandPage = demandAccess.retrievePublishedDemandsByUserId(pageDTO, userId, status);

        PageVO<DemandVO> pageVO = new PageVO<>();
        pageVO.setTotal(demandPage.getTotal());
        pageVO.setCurrent(demandPage.getCurrent());

        List<Demand> demands = demandPage.getRecords();
        pageVO.setList(demandBeanUtil._mapModelToDemandVO(demands));

        return ServerResponseEntity.success(pageVO);
    }

}
