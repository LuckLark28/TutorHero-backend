package com.seahigh.tutorheroes.service.access;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.service.access.mapper.ServiceRateStatisticsMapper;
import com.seahigh.tutorheroes.service.model.ServiceRateStatistics;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/5
 * @description
 */
@Repository
public class ServiceRateStatisticsAccess {
    @Resource
    private ServiceRateStatisticsMapper serviceRateStatisticsMapper;

    private final BaseQueryWrapperFactory<ServiceRateStatistics> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    public ServiceRateStatistics retrieveServiceRateStatisticsByServiceGoodsId(Long serviceGoodsId) {
        return serviceRateStatisticsMapper.selectById(serviceGoodsId);
    }

    public List<ServiceRateStatistics> retrieveServiceRateStatisticsByServiceGoodsIds(List<Long> serviceGoodsIds) {
        return serviceRateStatisticsMapper.selectBatchIds(serviceGoodsIds);
    }

    public void updateServiceRateStatistics(ServiceRateStatistics serviceRateStatistics) {
        serviceRateStatisticsMapper.updateById(serviceRateStatistics);
    }

    public List<ServiceRateStatistics> retrieveServiceRateStatisticsByTutorId(Long tutorId) {
        QueryWrapper<ServiceRateStatistics> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("tutor_id", tutorId);
        return serviceRateStatisticsMapper.selectList(queryWrapper);
    }

    public void createNew(ServiceRateStatistics serviceRateStatistics) {

        serviceRateStatisticsMapper.insert(serviceRateStatistics);
    }

    public void batchCreateNew(List<ServiceRateStatistics> serviceRateStatistics) {
        serviceRateStatisticsMapper.insertBatchSomeColumn(serviceRateStatistics);
    }

    public List<ServiceRateStatistics> retrieveAllServiceGoodsStatistics(Integer businessType) {
        QueryWrapper<ServiceRateStatistics> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("business_type", businessType);
        return serviceRateStatisticsMapper.selectList(queryWrapper);
    }

    public List<ServiceRateStatistics> retrieveZeroServiceGoodsStatistics(Integer businessType, Integer limit) {
        QueryWrapper<ServiceRateStatistics> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("business_type", businessType);
        queryWrapper.orderByAsc("total_rate_count");
        queryWrapper.orderByDesc("time_created");
        queryWrapper.last(StrUtil.format("limit {}", limit));
        return serviceRateStatisticsMapper.selectList(queryWrapper);
    }
}
