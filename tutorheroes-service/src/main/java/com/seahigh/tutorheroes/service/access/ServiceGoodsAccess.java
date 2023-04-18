package com.seahigh.tutorheroes.service.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.util.PageUtil;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsQueryDTO;
import com.seahigh.tutorheroes.service.access.mapper.ServiceGoodsMapper;
import com.seahigh.tutorheroes.service.model.ServiceGoods;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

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


    public void insert(ServiceGoods serviceGoods) {
        serviceGoodsMapper.insert(serviceGoods);
    }

    public ServiceGoods retrieveServiceGoodsById(Long id) {
        return serviceGoodsMapper.selectById(id);
    }

    public void updateServiceGoodsStatus(Long id, Integer status) {
        ServiceGoods serviceGoods = new ServiceGoods();
        serviceGoods.setId(id);
        serviceGoods.setStatus(status);
        serviceGoodsMapper.updateById(serviceGoods);
    }

    public Page<ServiceGoods> retrieveServiceGoodsInPage(PageDTO pageDTO, ServiceGoodsQueryDTO queryDTO) {

        Page<ServiceGoods> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());

        QueryWrapper<ServiceGoods> queryWrapper = pageUtil.retrievePage(pageDTO, queryDTO);

        return serviceGoodsMapper.selectPage(page, queryWrapper);
    }
}
