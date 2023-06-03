package com.seahigh.tutorheroes.demand.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.demand.DTO.DemandQueryDTO;
import com.seahigh.tutorheroes.demand.VO.DemandVO;
import com.seahigh.tutorheroes.demand.access.DemandAccess;
import com.seahigh.tutorheroes.demand.constant.DemandBudgetCurrencyEnum;
import com.seahigh.tutorheroes.demand.constant.DemandTypeEnum;
import com.seahigh.tutorheroes.demand.model.Demand;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class DemandService {
    @Resource
    private DemandAccess demandAccess;

    @Resource
    private UniversityFeignClient universityFeignClient;

    public void createDemand(Demand demand) {
        demandAccess.insertDemand(demand);
    }

    public DemandVO getDemand(Long demandId) {
        Demand demand = demandAccess.retrieveDemandById(demandId);
        return _mapDemandToDemandVO(demand);
    }

    public ServerResponseEntity<PageVO<DemandVO>> getDemandsInPage(PageDTO pageDTO, DemandQueryDTO demandQueryDTO) {
        Page<Demand> demandPage = demandAccess.retrieveDemandPage(pageDTO, demandQueryDTO);

        PageVO<DemandVO> pageVO = new PageVO<>();
        pageVO.setTotal(demandPage.getTotal());
        pageVO.setCurrent(demandPage.getCurrent());

        List<Demand> demands = demandPage.getRecords();
        if (demands.size() == 0) {
            pageVO.setList(Collections.emptyList());
            return ServerResponseEntity.success(pageVO);
        }

        List<DemandVO> demandVOS = new java.util.ArrayList<>();
        for (Demand demand : demands) {
            demandVOS.add(_mapDemandToDemandVO(demand));
        }
        pageVO.setList(demandVOS);
        return ServerResponseEntity.success(pageVO);
    }

    /**
     * 将Demand转换为DemandVO
     * @param demand
     * @return
     */
    private DemandVO _mapDemandToDemandVO(Demand demand) {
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
        // 从university服务中查询，但并不知道其长啥样
        if(demand.getCourseCategoryId() != null && !demand.getCourseCategoryId().isEmpty()) {
            CourseCategoryVO courseCategoryVO = universityFeignClient.getCourseCategoryById(
                    Long.valueOf(demand.getCourseCategoryId())).getData();
            // Get all the parent ids of the courseCategory
            List<Long> parentIds = new java.util.ArrayList<>();
            CourseCategoryVO parent = courseCategoryVO.getParent();
            while (parent != null) {
                parentIds.add(parent.getId());
                parent = parent.getParent();
            }
            // Add the courseCategory itself to the parentIds
            parentIds.add(courseCategoryVO.getId());

            // Map parentIds to abilities using CourseCategoryVO ChineseName
            List<String> abilities = new java.util.ArrayList<>();
            for (Long parentId : parentIds) {
                CourseCategoryVO courseCategory = universityFeignClient.getCourseCategoryById(parentId).getData();
                abilities.add(courseCategory.getChineseName());
            }
            demandVO.setAbilities(abilities);
        }

        // Copy budgetCurrency from Integer to String,
        if(demand.getBudgetCurrency() != null) {
            demandVO.setBudgetCurrency(DemandBudgetCurrencyEnum.values()[demand.getBudgetCurrency() - 1].currency);
        }

        return demandVO;
    }
}
