package com.seahigh.tutorheroes.service.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.service.access.mapper.ServicePricePackageMapper;
import com.seahigh.tutorheroes.service.constant.PricePackageTypeConstant;
import com.seahigh.tutorheroes.service.model.ServicePricePackage;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/17
 * @description
 */
@Repository
public class ServicePricePackageAccess {

    @Resource
    private ServicePricePackageMapper servicePricePackageMapper;

    private final BaseQueryWrapperFactory<ServicePricePackage> queryFactory = new BaseQueryWrapperFactory<>();

    public Long insert(ServicePricePackage servicePricePackage) {
        servicePricePackageMapper.insert(servicePricePackage);
        return servicePricePackage.getId();
    }

    public List<ServicePricePackage> retrievePricePackagesByServiceGoodsId(Long serviceGoodsId) {
        QueryWrapper<ServicePricePackage> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("service_goods_id", serviceGoodsId);
        return servicePricePackageMapper.selectList(queryWrapper);
    }

    public List<ServicePricePackage> retrieveBasicPricePackagesByServiceGoodsIds(List<Long> serviceGoodsIds) {
        QueryWrapper<ServicePricePackage> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("service_goods_id", serviceGoodsIds);
        queryWrapper.eq("type", PricePackageTypeConstant.BASIC);
        return servicePricePackageMapper.selectList(queryWrapper);
    }
}
