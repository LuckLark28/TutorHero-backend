package com.seahigh.tutorheroes.service.access;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.model.BaseModel;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.database.util.PageUtil;
import com.seahigh.tutorheroes.service.DTO.BackstageServiceQueryDTO;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsQueryDTO;
import com.seahigh.tutorheroes.service.access.mapper.ServiceGoodsMapper;
import com.seahigh.tutorheroes.service.constant.ServiceGoodsStatusConstant;
import com.seahigh.tutorheroes.service.model.ServiceGoods;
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
public class ServiceGoodsAccess {

    @Resource
    private ServiceGoodsMapper serviceGoodsMapper;

    private final PageUtil<ServiceGoods, ServiceGoodsQueryDTO> pageUtil = new PageUtil<>();

    private final BaseQueryWrapperFactory<ServiceGoods> queryFactory = new BaseQueryWrapperFactory<>();


    public void insert(ServiceGoods serviceGoods) {
        serviceGoodsMapper.insert(serviceGoods);
    }

    public void batchInsert(List<ServiceGoods> serviceGoodsList) {
        serviceGoodsMapper.insertBatchSomeColumn(serviceGoodsList);
    }

    public ServiceGoods retrieveServiceGoodsById(Long id) {
        return serviceGoodsMapper.selectById(id);
    }

    public List<ServiceGoods> retrieveServiceGoodsByIds(List<Long> ids) {
        return serviceGoodsMapper.selectBatchIds(ids);
    }

    public List<ServiceGoods> retrieveOnSaleServiceGoodsByIds(List<Long> ids) {
        QueryWrapper<ServiceGoods> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("id", ids);
        queryWrapper.eq("status", ServiceGoodsStatusConstant.ON_SALE);
        return serviceGoodsMapper.selectList(queryWrapper);
    }

    public List<ServiceGoods> retrieveServiceGoodsByStatisticsDesc(Integer businessType, Integer limit) {
        return serviceGoodsMapper.selectBestSellingServiceGoods(businessType, limit);
    }

    public void updateServiceGoodsStatus(Long id, Integer status) {
        ServiceGoods serviceGoods = new ServiceGoods();
        serviceGoods.setId(id);
        serviceGoods.setStatus(status);
        serviceGoodsMapper.updateById(serviceGoods);
    }

    public Page<ServiceGoods> retrieveServiceGoodsInPage(PageDTO pageDTO, BackstageServiceQueryDTO queryDTO) {
        Page<ServiceGoods> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());

        PageUtil<ServiceGoods, BackstageServiceQueryDTO> baseModelObjectPageUtil = new PageUtil<>();
        QueryWrapper<ServiceGoods> queryWrapper = baseModelObjectPageUtil.retrievePage(pageDTO, queryDTO);

        return serviceGoodsMapper.selectPage(page, queryWrapper);
    }

    public List<ServiceGoods> retrieveServiceGoodsByTutorIdAndStatus(Long tutorId, Integer status) {
        QueryWrapper<ServiceGoods> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("tutor_id", tutorId);
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        return serviceGoodsMapper.selectList(queryWrapper);
    }

    public void updateServiceGoodsById(ServiceGoods passedInServiceGoods, String... modifyFields) {
        ServiceGoods serviceGoods = new ServiceGoods();
        serviceGoods.setId(passedInServiceGoods.getId());
        for (String modifyField : modifyFields) {
            BeanUtil.setProperty(serviceGoods, modifyField, BeanUtil.getProperty(passedInServiceGoods, modifyField));
        }
        serviceGoodsMapper.updateById(serviceGoods);
    }

    public void updateServiceGoodsById(ServiceGoods serviceGoods) {
        serviceGoodsMapper.updateById(serviceGoods);
    }

    public List<ServiceGoods> retrieveServiceGoodsByCourseCategoryIds(List<Long> courseCategoryIds, Integer businessType) {
        if (courseCategoryIds.isEmpty()) {
            return new ArrayList<>();
        }
        QueryWrapper<ServiceGoods> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("course_category_id", courseCategoryIds);
        queryWrapper.eq("business_type", businessType);
        queryWrapper.eq("status", ServiceGoodsStatusConstant.ON_SALE);
        queryWrapper.orderByDesc("time_created").last("limit 8");
        return serviceGoodsMapper.selectList(queryWrapper);
    }

    public Page<ServiceGoods> retrieveServiceGoodsPage(Page<ServiceGoods> page, ServiceGoodsQueryDTO serviceGoodsQueryDTO) {
        return serviceGoodsMapper.iSelectPage(page, serviceGoodsQueryDTO);
    }

    public void offSaleTutorServiceGoods(Long tutorId, List<Long> courseCategoryIds) {
        QueryWrapper<ServiceGoods> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("tutor_id", tutorId);
        queryWrapper.in("course_category_id", courseCategoryIds);
        ServiceGoods serviceGoods = new ServiceGoods();
        serviceGoods.setStatus(ServiceGoodsStatusConstant.VIOLATION);
        serviceGoodsMapper.update(serviceGoods, queryWrapper);
    }
}
