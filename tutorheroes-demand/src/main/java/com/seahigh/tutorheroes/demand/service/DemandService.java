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
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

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
        demandVO.setType(Objects.requireNonNull(DemandTypeEnum.getByValue(Integer.valueOf(demand.getType()))).name);

        // Manually copy the fileUrl to attachments
        if (!demand.getFileUrl().isEmpty()) {
            // 移除开始和结束的方括号
            String urls = demand.getFileUrl().substring(1, demand.getFileUrl().length() - 1);
            // 根据逗号分割字符串并去除空格
            demandVO.setAttachments(List.of(urls.split("\\s*,\\s*")));
        }

        // Map courseCategoryId to abilities.
        CourseCategoryVO courseCategoryVO = universityFeignClient.getCourseCategoryById(demand.getCourseCategoryId()).getData();
        demandVO.setAbility(courseCategoryVO);
        log.info("courseCategoryVO: {}", courseCategoryVO);
        log.info("courseCategoryVO.getParent(): {}", courseCategoryVO.getParent());

        // Map universityId from Demand to UniversityBasicInfoVO
        if(demand.getUniversityId() != null && demand.getUniversityId() != 0) {
            UniversityBasicInfoVO universityBasicInfoVO = universityFeignClient.getUniversityBasicInfo(demand.getUniversityId()).getData();
            demandVO.setUniversity(universityBasicInfoVO);
        }

        // Copy budgetCurrency from Integer to String
        demandVO.setBudgetCurrency(Objects.requireNonNull(DemandBudgetCurrencyEnum.getByValue(demand.getBudgetCurrency())).currency);

        return demandVO;
    }
}
