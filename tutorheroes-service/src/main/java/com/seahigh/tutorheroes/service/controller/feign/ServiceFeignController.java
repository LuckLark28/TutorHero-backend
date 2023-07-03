package com.seahigh.tutorheroes.service.controller.feign;

import com.seahigh.tutorheroes.remote.service.DTO.ServiceRateStatisticsDTO;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.VO.ServiceRateVO;
import com.seahigh.tutorheroes.remote.service.feign.ServiceGoodsFeignClient;
import com.seahigh.tutorheroes.service.service.ServiceGoodsService;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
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
    public ServiceGoodsBasicInfoVO getServiceBasicInfo(Long id, boolean includingCourseCategory, boolean includingTutor, boolean includingRate) {
        return serviceGoodsService.getServiceGoodsBasicInfo(id, includingCourseCategory, includingTutor, includingRate);
    }

    @Override
    public List<ServiceGoodsBasicInfoVO> getServiceBasicInfos(List<Long> ids, boolean includingCourseCategory, boolean includingTutor, boolean includingRate) {
        return serviceGoodsService.getServiceGoodsBasicInfos(ids, includingCourseCategory, includingTutor, includingRate);
    }

    @Override
    public Boolean updateServiceStatistics(ServiceRateStatisticsDTO serviceRateStatisticsDTO) {
        return serviceGoodsService.updateServiceRateStatistics(serviceRateStatisticsDTO);
    }

    @Override
    public List<ServiceRateVO> getServiceStatisticsByTutorId(Long tutorId) {
        return serviceGoodsService.getServiceRateStatisticsByTutorId(tutorId);
    }

    @Override
    public void pauseServiceGoods(Long tutorId, List<Long> courseCategoryIds) {
        serviceGoodsService.pauseTutorServiceGoods(tutorId, courseCategoryIds);
    }
}
