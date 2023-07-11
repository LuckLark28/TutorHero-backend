package com.seahigh.tutorheroes.service.access.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsQueryDTO;
import com.seahigh.tutorheroes.service.model.PricePackageField;
import com.seahigh.tutorheroes.service.model.ServiceGoods;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/17
 * @description
 */
public interface ServiceGoodsMapper extends BaseMapper<ServiceGoods> {
    /**
     * 查询分页
     * @param page 分页对象，必须位于第一个参数位置
     * @param serviceGoodsQueryDTO 查询条件
     * @return 分页对象
     */
    Page<ServiceGoods> iSelectPage(@Param("page") Page<ServiceGoods> page, @Param("query") ServiceGoodsQueryDTO serviceGoodsQueryDTO);

    List<ServiceGoods> selectBestSellingServiceGoods(@Param("businessType") Integer businessType, @Param("limit") Integer limit);

    int insertBatchSomeColumn(@Param("list") List<ServiceGoods> batchList);
}
