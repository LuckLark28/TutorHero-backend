package com.seahigh.tutorheroes.demand.service;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.demand.VO.DemandVO;
import com.seahigh.tutorheroes.demand.access.DemandAccess;
import com.seahigh.tutorheroes.demand.constant.DemandBudgetCurrencyEnum;
import com.seahigh.tutorheroes.demand.constant.DemandTypeEnum;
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

    public DemandVO getDemand(Long demandId) {
        Demand demand = demandAccess.retrieveDemandById(demandId);
        DemandVO demandVO = BeanUtil.copyProperties(demand, DemandVO.class);

        // Manually changing Type to Chinese Type
        if (demand.getType() != null && !demand.getType().isEmpty()) {
            demandVO.setType(DemandTypeEnum.values()[Integer.parseInt(demand.getType())].name);
        }

        // Manually copy the fileUrl to attachments
        if (demand.getFileUrl() != null && !demand.getFileUrl().isEmpty()) {
            demandVO.setAttachments(demand.getFileUrl().split(","));
        }

        // Copy courseCategoryId to abilities.
        // TODO: 从university服务中查询，但并不知道其长啥样
        if(demand.getCourseCategoryId() != null && !demand.getCourseCategoryId().isEmpty()) {
            demandVO.setAbilities(new String[]{demand.getCourseCategoryId()});
        }

        // Copy budgetCurrency from Integer to String,
        if(demand.getBudgetCurrency() != null) {
            demandVO.setBudgetCurrency(DemandBudgetCurrencyEnum.values()[demand.getBudgetCurrency()].currency);
        }

        return demandVO;
    }
}
