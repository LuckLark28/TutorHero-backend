package com.seahigh.tutorheroes.service.access.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seahigh.tutorheroes.service.model.ServicePricePackage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/17
 * @description
 */
public interface ServicePricePackageMapper extends BaseMapper<ServicePricePackage> {

    int insertBatchSomeColumn(@Param("list") List<ServicePricePackage> batchList);
}
