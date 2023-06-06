package com.seahigh.tutorheroes.service.access;

import com.seahigh.tutorheroes.service.access.mapper.ServiceRateStatisticsMapper;
import com.seahigh.tutorheroes.service.model.ServiceRateStatistics;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/6/5
 * @description
 */
@Repository
public class ServiceRateStatisticsAccess {
    @Resource
    private ServiceRateStatisticsMapper serviceRateStatisticsMapper;

//    private final BaseQueryWrapperFactory<ServiceRateStatistics> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    public ServiceRateStatistics retrieveServiceRateStatisticsByServiceGoodsId(Long serviceGoodsId) {
        return serviceRateStatisticsMapper.selectById(serviceGoodsId);
    }

    public Boolean updateServiceRateStatistics(ServiceRateStatistics serviceRateStatistics) {
        return serviceRateStatisticsMapper.updateById(serviceRateStatistics) > 0;
    }
}
