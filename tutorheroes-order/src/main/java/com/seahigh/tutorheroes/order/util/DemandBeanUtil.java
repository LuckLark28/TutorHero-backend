package com.seahigh.tutorheroes.order.util;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.order.VO.demand.BidVO;
import com.seahigh.tutorheroes.order.VO.demand.DemandBasicVO;
import com.seahigh.tutorheroes.order.VO.demand.DemandVO;
import com.seahigh.tutorheroes.order.access.demand.DemandAccess;
import com.seahigh.tutorheroes.order.constant.demand.DemandStatusEnum;
import com.seahigh.tutorheroes.order.model.demand.Bid;
import com.seahigh.tutorheroes.order.model.demand.Demand;
import com.seahigh.tutorheroes.remote.service.constant.BusinessTypeConstant;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.remote.university.feign.CourseCategoryFeignClient;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@Component
@Slf4j
public class DemandBeanUtil {
    @Resource
    private DemandAccess demandAccess;
    @Resource
    private CourseCategoryFeignClient courseCategoryFeignClient;
    @Resource
    private UniversityFeignClient universityFeignClient;

    public List<BidVO> _mapModelToBidVO(List<Bid> bids, Boolean includingDemand) {
        Map<Long, DemandBasicVO> demandBasicVOMap = new HashMap<>();
        if (includingDemand) {
            List<Long> demandIds = bids.stream().map(Bid::getDemandId).collect(Collectors.toList());
            List<Demand> demands = demandAccess.retrieveDemandById(demandIds);
            List<Long> courseCategoryIds = demands.stream().map(Demand::getCourseCategoryId).collect(Collectors.toList());
            List<CourseCategoryVO> courseCategories = courseCategoryFeignClient.getCourseCategoriesByIds(courseCategoryIds);
            Map<Long, CourseCategoryVO> courseCategoryVOMap = courseCategories.stream().collect(Collectors.toMap(CourseCategoryVO::getId, e -> e));
            for (Demand demand : demands) {
                DemandBasicVO demandBasicVO = mapModelToDemandBasicVO(demand, courseCategoryVOMap.get(demand.getCourseCategoryId()));
                demandBasicVOMap.put(demand.getId(), demandBasicVO);
            }
        }
        List<BidVO> bidVOList = new ArrayList<>();
        for (Bid bid : bids) {
            BidVO bidVO = mapModelToBidVO(bid, demandBasicVOMap.getOrDefault(bid.getDemandId(), null));
            bidVOList.add(bidVO);
        }

        return bidVOList;
    }

    public BidVO mapModelToBidVO(Bid bid, DemandBasicVO demandBasicVO) {
        BidVO bidVO = BeanUtil.copyProperties(bid, BidVO.class);
        bidVO.setDemand(demandBasicVO);
        return bidVO;
    }

    public BidVO _mapModelToBidVO(Bid bid) {
        BidVO bidVO = BeanUtil.copyProperties(bid, BidVO.class);
        Demand demand = demandAccess.retrieveDemandById(bid.getDemandId());
        CourseCategoryVO courseCategoryVO = courseCategoryFeignClient.getCourseCategoryById(demand.getCourseCategoryId());
        DemandBasicVO demandBasicVO = mapModelToDemandBasicVO(demand, courseCategoryVO);
        bidVO.setDemand(demandBasicVO);
        return bidVO;
    }

    public DemandBasicVO mapModelToDemandBasicVO(Demand demand, CourseCategoryVO courseCategoryVO) {
        DemandBasicVO demandBasicVO = BeanUtil.copyProperties(demand, DemandBasicVO.class);
        demandBasicVO.setBusinessType(BusinessTypeConstant.getNameByValue(demand.getBusinessType()));
        demandBasicVO.setFileUrls(Arrays.asList(demand.getFileUrl().split(",")));
        demandBasicVO.setStatus(DemandStatusEnum.getByValue(demand.getStatus()).getName());
        demandBasicVO.setAbility(courseCategoryVO);
        return demandBasicVO;
    }

    /**
     * 将Demand转换为DemandVO
     * @param demand Demand 对象
     * @return DemandVO 对象
     */
    public DemandVO mapModelToDemandVO(Demand demand, CourseCategoryVO courseCategoryVO, UniversityBasicInfoVO universityBasicInfoVO) {
        DemandVO demandVO = BeanUtil.copyProperties(demand, DemandVO.class);
        demandVO.setBusinessType(BusinessTypeConstant.getNameByValue(demand.getBusinessType()));
        demandVO.setFileUrls(Arrays.asList(demand.getFileUrl().split(",")));
        demandVO.setStatus(DemandStatusEnum.getByValue(demand.getStatus()).getName());

        demandVO.setAbility(courseCategoryVO);

        if (demand.getUniversityId() != 0) {
            demandVO.setUniversity(universityBasicInfoVO);
        }

        return demandVO;
    }

    public DemandVO _mapModelToDemandVO(Demand demand) {
        CourseCategoryVO courseCategoryVO = courseCategoryFeignClient.getCourseCategoryById(demand.getCourseCategoryId());
        UniversityBasicInfoVO universityBasicInfo = null;
        if (demand.getUniversityId() != 0) {
             universityBasicInfo = universityFeignClient.getUniversityBasicInfo(demand.getUniversityId());
        }
        return mapModelToDemandVO(demand, courseCategoryVO, universityBasicInfo);
    }

    public List<DemandVO> _mapModelToDemandVO(List<Demand> demandList) {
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
            DemandVO demandVO = mapModelToDemandVO(demand, courseCategoryVOMap.get(demand.getCourseCategoryId()), universityBasicInfoVOMap.getOrDefault(demand.getUniversityId(), null));
            demandVOList.add(demandVO);
        }
        return demandVOList;
    }

}
