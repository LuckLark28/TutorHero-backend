package com.seahigh.tutorheroes.service.access;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.service.access.mapper.ServicePricePackageMapper;
import com.seahigh.tutorheroes.service.constant.PricePackageConstant;
import com.seahigh.tutorheroes.service.model.ServicePricePackage;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.ArrayList;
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

    public void batchInsert(List<ServicePricePackage> servicePricePackageList) {
        servicePricePackageMapper.insertBatchSomeColumn(servicePricePackageList);
    }

    public List<ServicePricePackage> retrievePricePackagesByServiceGoodsId(Long serviceGoodsId) {
        QueryWrapper<ServicePricePackage> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("service_goods_id", serviceGoodsId);
        return servicePricePackageMapper.selectList(queryWrapper);
    }

    public List<ServicePricePackage> retrieveBasicPricePackagesByServiceGoodsIds(List<Long> serviceGoodsIds) {
        if (serviceGoodsIds.isEmpty()) {
            return new ArrayList<>();
        }
        QueryWrapper<ServicePricePackage> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("service_goods_id", serviceGoodsIds);
        queryWrapper.eq("type", PricePackageConstant.BASIC);
        return servicePricePackageMapper.selectList(queryWrapper);
    }

    public void updateById(ServicePricePackage changedPricePackage, String... servicePricePackageModifiableFields) {
        ServicePricePackage servicePricePackage = new ServicePricePackage();
        for (String servicePricePackageModifiableField : servicePricePackageModifiableFields) {
            BeanUtil.setProperty(servicePricePackage, servicePricePackageModifiableField, BeanUtil.getProperty(changedPricePackage, servicePricePackageModifiableField));
        }
        servicePricePackage.setId(changedPricePackage.getId());
        servicePricePackageMapper.updateById(servicePricePackage);
    }

    public void deleteBatchByIds(List<Long> ids) {
        ServicePricePackage servicePricePackage = new ServicePricePackage();
        servicePricePackage.setTimeDeleted(TimeUtils.now());
        if (ids.size() == 1) {
            servicePricePackage.setId(ids.get(0));
            servicePricePackageMapper.updateById(servicePricePackage);
        } else {
            QueryWrapper<ServicePricePackage> queryWrapper = queryFactory.getQueryWrapper();
            queryWrapper.in("id", ids);
            servicePricePackageMapper.update(servicePricePackage, queryWrapper);
        }
    }
}
