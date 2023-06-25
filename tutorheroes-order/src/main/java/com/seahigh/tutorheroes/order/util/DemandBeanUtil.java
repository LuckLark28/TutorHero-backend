package com.seahigh.tutorheroes.order.util;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.order.VO.demand.DemandBasicVO;
import com.seahigh.tutorheroes.order.VO.demand.DemandVO;
import com.seahigh.tutorheroes.order.access.demand.DemandAccess;
import com.seahigh.tutorheroes.order.constant.demand.DemandStatusEnum;
import com.seahigh.tutorheroes.order.model.demand.Demand;
import com.seahigh.tutorheroes.remote.service.constant.BusinessTypeConstant;
import com.seahigh.tutorheroes.remote.service.feign.ServiceGoodsFeignClient;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.remote.university.feign.CourseCategoryFeignClient;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.remote.user.feign.UserFeignClient;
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
    private CourseCategoryFeignClient courseCategoryFeignClient;
    @Resource
    private UniversityFeignClient universityFeignClient;
    @Resource
    private UserFeignClient userFeignClient;

    public DemandBasicVO mapModelToDemandBasicVO(Demand demand, CourseCategoryVO courseCategoryVO) {
        DemandBasicVO demandBasicVO = BeanUtil.copyProperties(demand, DemandBasicVO.class);
        demandBasicVO.setBusinessType(BusinessTypeConstant.getNameByValue(demand.getBusinessType()));
        demandBasicVO.setStatus(DemandStatusEnum.getByValue(demand.getStatus()).getName());
        demandBasicVO.setAbility(courseCategoryVO);
        return demandBasicVO;
    }

    /**
     * 将Demand转换为DemandVO
     * @param demand Demand 对象
     * @return DemandVO 对象
     */
    public DemandVO mapModelToDemandVO(Demand demand, UserPublicVO userPublicVO, CourseCategoryVO courseCategoryVO, UniversityBasicInfoVO universityBasicInfoVO) {
        DemandVO demandVO = BeanUtil.copyProperties(demand, DemandVO.class);
        demandVO.setBusinessType(BusinessTypeConstant.getNameByValue(demand.getBusinessType()));
        if (!demand.getFileUrl().isEmpty()) {
            demandVO.setFileUrls(Arrays.asList(demand.getFileUrl().split(",")));
        }
        demandVO.setStatus(DemandStatusEnum.getByValue(demand.getStatus()).getName());

        demandVO.setUserBasicInfo(userPublicVO);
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

        Long userId = demand.getUserId();
        UserPublicVO userPublicInfo = userFeignClient.getUserPublicInfoByUserId(userId);
        return mapModelToDemandVO(demand, userPublicInfo, courseCategoryVO, universityBasicInfo);
    }

    public List<DemandVO> _mapModelToDemandVO(List<Demand> demandList) {
        if (demandList.size() == 0) {
            return Collections.emptyList();
        }

        List<Long> courseCategoryIds = new ArrayList<>();
        List<Long> universityIds = new ArrayList<>();
        List<Long> userIds = new ArrayList<>();

        for (Demand demand : demandList) {
            courseCategoryIds.add(demand.getCourseCategoryId());
            if (demand.getUniversityId() != 0) {
                universityIds.add(demand.getUniversityId());
            }
            userIds.add(demand.getUserId());
        }

        List<CourseCategoryVO> courseCategoriesByIds = courseCategoryFeignClient.getCourseCategoriesByIds(courseCategoryIds);
        Map<Long, CourseCategoryVO> courseCategoryVOMap = courseCategoriesByIds.stream().collect(Collectors.toMap(CourseCategoryVO::getId, e -> e));

        Map<Long, UniversityBasicInfoVO> universityBasicInfoVOMap = new HashMap<>();
        if (universityIds.size() > 0) {
            List<UniversityBasicInfoVO> universityBasicInfoByIds = universityFeignClient.getUniversityBasicInfoByIds(universityIds);
            universityBasicInfoVOMap = universityBasicInfoByIds.stream().collect(Collectors.toMap(UniversityBasicInfoVO::getId, e -> e));
        }

        List<UserPublicVO> userPublicInfosByIds = userFeignClient.getUserPublicInfosByIds(userIds);
        Map<Long, UserPublicVO> userIdMap = userPublicInfosByIds.stream().collect(Collectors.toMap(UserPublicVO::getId, e -> e));


        List<DemandVO> demandVOList = new ArrayList<>();
        for (Demand demand : demandList) {
            DemandVO demandVO = mapModelToDemandVO(demand, userIdMap.get(demand.getUserId()), courseCategoryVOMap.get(demand.getCourseCategoryId()), universityBasicInfoVOMap.getOrDefault(demand.getUniversityId(), null));
            demandVOList.add(demandVO);
        }
        return demandVOList;
    }

}
