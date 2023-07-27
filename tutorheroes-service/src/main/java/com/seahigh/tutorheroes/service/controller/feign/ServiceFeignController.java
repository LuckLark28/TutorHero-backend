package com.seahigh.tutorheroes.service.controller.feign;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.service.DTO.ServiceRateStatisticsDTO;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.VO.ServiceRateVO;
import com.seahigh.tutorheroes.remote.service.feign.ServiceGoodsFeignClient;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsQueryDTO;
import com.seahigh.tutorheroes.service.service.ServiceGoodsService;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/20
 * @description
 */
@RestController
public class ServiceFeignController implements ServiceGoodsFeignClient {
    @Resource
    private ServiceGoodsService serviceGoodsService;

    @Override
    public ServerResponseEntity<ServiceGoodsBasicInfoVO> getServiceBasicInfo(Long id, boolean includingCourseCategory, boolean includingTutor, boolean includingRate) {
        return ServerResponseEntity.success(serviceGoodsService.getServiceGoodsBasicInfo(id, includingCourseCategory, includingTutor, includingRate));
    }

    @Override
    public ServerResponseEntity<List<ServiceGoodsBasicInfoVO>> getServiceBasicInfos(List<Long> ids, boolean includingCourseCategory, boolean includingTutor, boolean includingRate) {
        return ServerResponseEntity.success(serviceGoodsService.getServiceGoodsBasicInfos(ids, includingCourseCategory, includingTutor, includingRate));
    }

    @Override
    public ServerResponseEntity<String> updateServiceStatistics(ServiceRateStatisticsDTO serviceRateStatisticsDTO) {
        serviceGoodsService.updateServiceRateStatistics(serviceRateStatisticsDTO);
        return ServerResponseEntity.success("OK");
    }

    @Override
    public ServerResponseEntity<List<ServiceRateVO>> getServiceStatisticsByTutorId(Long tutorId) {
        return ServerResponseEntity.success(serviceGoodsService.getServiceRateStatisticsByTutorId(tutorId));
    }

    @Override
    public ServerResponseEntity<String> pauseServiceGoods(Long tutorId, List<Long> courseCategoryIds) {
        serviceGoodsService.offSaleTutorServiceGoods(tutorId, courseCategoryIds);
        return ServerResponseEntity.success("OK");
    }

    @Override
    public ServerResponseEntity<List<ServiceGoodsBasicInfoVO>> getServiceGoodsByBusinessTypeAndCourseCategory(Integer businessType, Long courseCategoryId) {
        PageDTO pageDTO = new PageDTO();
        pageDTO.setPageNum(1);
        pageDTO.setPageSize(10);
        ServiceGoodsQueryDTO serviceGoodsQueryDTO = new ServiceGoodsQueryDTO();
        serviceGoodsQueryDTO.setBusinessType(businessType);
        serviceGoodsQueryDTO.setCourseCategoryId(Collections.singletonList(courseCategoryId));
        PageVO<ServiceGoodsBasicInfoVO> serviceGoodsPages = serviceGoodsService.getServiceGoodsPages(pageDTO, serviceGoodsQueryDTO);
        return ServerResponseEntity.success(serviceGoodsPages.getList());
    }
}
