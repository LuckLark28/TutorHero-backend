package com.seahigh.tutorheroes.order.service.demand;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.demand.DemandDTO;
import com.seahigh.tutorheroes.order.DTO.demand.DemandQueryDTO;
import com.seahigh.tutorheroes.order.VO.demand.DemandVO;
import com.seahigh.tutorheroes.order.access.demand.DemandAccess;
import com.seahigh.tutorheroes.order.constant.demand.DemandStatusEnum;
import com.seahigh.tutorheroes.order.model.demand.Demand;
import com.seahigh.tutorheroes.remote.service.constant.BusinessTypeConstant;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.remote.university.feign.CourseCategoryFeignClient;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DemandService {
    @Resource
    private DemandAccess demandAccess;
    @Resource
    private CourseCategoryFeignClient courseCategoryFeignClient;

    @Resource
    private UniversityFeignClient universityFeignClient;

    public ServerResponseEntity<String> createDemand(DemandDTO demandDTO) {
        // TODO redis 存储每日发布需求次数，最多两次
        Demand demand = BeanUtil.copyProperties(demandDTO, Demand.class, "businessType");
        demand.setFileUrl(String.join(",", demandDTO.getFileUrl()));
        demand.setBusinessType(BusinessTypeConstant.getValueByName(demandDTO.getBusinessType()));
        demand.setUserId(AuthUserContext.get().getId());
        demandAccess.insertDemand(demand);
        return ServerResponseEntity.success("OK!");
    }

    public ServerResponseEntity<DemandVO> getDemand(Long demandId) {
        Demand demand = demandAccess.retrieveDemandById(demandId);
        if (demand == null) {
            return ServerResponseEntity.showFailMsg("需求不存在");
        }
        return ServerResponseEntity.success(_mapDemandToDemandVO(demand));
    }

    public ServerResponseEntity<PageVO<DemandVO>> getDemandsInPage(PageDTO pageDTO, DemandQueryDTO demandQueryDTO, Integer status) {
        Page<Demand> demandPage = demandAccess.retrieveDemandPage(pageDTO, demandQueryDTO, status);

        PageVO<DemandVO> pageVO = new PageVO<>();
        pageVO.setTotal(demandPage.getTotal());
        pageVO.setCurrent(demandPage.getCurrent());

        List<Demand> demands = demandPage.getRecords();
        pageVO.setList(_mapModelToDemandVO(demands));

        return ServerResponseEntity.success(pageVO);
    }

    public ServerResponseEntity<PageVO<DemandVO>> getSelfPublishedDemandInPage(PageDTO pageDTO, Long userId, Integer status) {
        Page<Demand> demandPage = demandAccess.retrievePublishedDemandsByUserId(pageDTO, userId, status);

        PageVO<DemandVO> pageVO = new PageVO<>();
        pageVO.setTotal(demandPage.getTotal());
        pageVO.setCurrent(demandPage.getCurrent());

        List<Demand> demands = demandPage.getRecords();
        pageVO.setList(_mapModelToDemandVO(demands));

        return ServerResponseEntity.success(pageVO);
    }

    /**
     * 将Demand转换为DemandVO
     * @param demand Demand 对象
     * @return DemandVO 对象
     */
    private DemandVO _mapDemandToDemandVO(Demand demand) {
        DemandVO demandVO = BeanUtil.copyProperties(demand, DemandVO.class);
        demandVO.setBusinessType(BusinessTypeConstant.getNameByValue(demand.getBusinessType()));
        demandVO.setFileUrls(Arrays.asList(demand.getFileUrl().split(",")));
        demandVO.setStatus(DemandStatusEnum.getByValue(demand.getStatus()).getName());

        CourseCategoryVO courseCategoryById = courseCategoryFeignClient.getCourseCategoryById(demand.getCourseCategoryId());
        demandVO.setAbility(courseCategoryById);
        log.info("courseCategoryVO: {}", courseCategoryById);

        // Map universityId from Demand to UniversityBasicInfoVO
        if (demand.getUniversityId() != 0) {
            UniversityBasicInfoVO universityBasicInfoVO = universityFeignClient.getUniversityBasicInfo(demand.getUniversityId());
            demandVO.setUniversity(universityBasicInfoVO);
        }

        return demandVO;
    }

    private List<DemandVO> _mapModelToDemandVO(List<Demand> demandList) {
        if (demandList.size() == 0) {
            return Collections.emptyList();
        }

        List<Long> courseCategoryIds = demandList.stream().map(Demand::getCourseCategoryId).collect(Collectors.toList());
        List<CourseCategoryVO> courseCategoriesByIds = courseCategoryFeignClient.getCourseCategoriesByIds(courseCategoryIds);
        Map<Long, CourseCategoryVO> courseCategoryVOMap = courseCategoriesByIds.stream().collect(Collectors.toMap(CourseCategoryVO::getId, e -> e));

        List<Long> universityIds = demandList.stream().map(Demand::getUniversityId).filter(e -> e != 0).collect(Collectors.toList());
        Map<Long, UniversityBasicInfoVO> universityBasicInfoVOMap = new HashMap<>();
        if (universityIds.size() > 0) {
            List<UniversityBasicInfoVO> universityBasicInfoByIds = universityFeignClient.getUniversityBasicInfoByIds(universityIds);
            universityBasicInfoVOMap = universityBasicInfoByIds.stream().collect(Collectors.toMap(UniversityBasicInfoVO::getId, e -> e));
        }

        List<DemandVO> demandVOList = new ArrayList<>();
        for (Demand demand : demandList) {
            DemandVO demandVO = BeanUtil.copyProperties(demand, DemandVO.class);
            demandVO.setBusinessType(BusinessTypeConstant.getNameByValue(demand.getBusinessType()));
            demandVO.setFileUrls(Arrays.asList(demand.getFileUrl().split(",")));
            demandVO.setStatus(DemandStatusEnum.getByValue(demand.getStatus()).getName());
            demandVO.setUniversity(universityBasicInfoVOMap.getOrDefault(demand.getUniversityId(), null));
            demandVO.setAbility(courseCategoryVOMap.get(demand.getCourseCategoryId()));
            demandVOList.add(demandVO);
        }
        return demandVOList;
    }
}
