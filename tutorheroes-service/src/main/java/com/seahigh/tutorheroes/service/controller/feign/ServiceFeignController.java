package com.seahigh.tutorheroes.service.controller.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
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
    public ServerResponseEntity<ServiceGoodsBasicInfoVO> getServiceBasicInfo(Long id) {
        return serviceGoodsService.getServiceGoodsBasicInfo(id);
    }

    @Override
    public ServerResponseEntity<List<ServiceGoodsBasicInfoVO>> getServiceBasicInfos(List<Long> ids) {
        return serviceGoodsService.getServiceGoodsBasicInfos(ids);
    }

    @Override
    public Boolean updateServiceStatistics(ServiceRateStatisticsDTO serviceRateStatisticsDTO) {
        return serviceGoodsService.updateServiceRateStatistics(serviceRateStatisticsDTO);
    }

    @Override
    public List<ServiceRateVO> getServiceStatisticsByTutorId(Long tutorId) {
        return serviceGoodsService.getServiceRateStatisticsByTutorId(tutorId);
    }
}
