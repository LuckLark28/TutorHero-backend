package com.seahigh.tutorheroes.university.access.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seahigh.tutorheroes.university.model.OrderCaseFile;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/7/21
 * @description
 */
public interface OrderCaseFileMapper extends BaseMapper<OrderCaseFile> {
    int insertBatchSomeColumn(@Param("list") List<OrderCaseFile> batchList);
}
