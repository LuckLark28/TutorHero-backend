package com.seahigh.tutorheroes.service.access.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seahigh.tutorheroes.service.model.ServiceRateStatistics;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/5
 * @description
 */
public interface ServiceRateStatisticsMapper extends BaseMapper<ServiceRateStatistics> {
    int insertBatchSomeColumn(@Param("list") List<ServiceRateStatistics> serviceRateStatistics);
}
