package com.seahigh.tutorheroes.university.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.university.access.mapper.OrderCaseFileMapper;
import com.seahigh.tutorheroes.university.model.OrderCaseFile;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/7/21
 * @description
 */
@Repository
public class OrderCaseFileAccess {
    @Resource
    private OrderCaseFileMapper orderCaseFileMapper;

    private final BaseQueryWrapperFactory<OrderCaseFile> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    public void batchInsert(List<OrderCaseFile> orderCaseFileList) {
        orderCaseFileMapper.insertBatchSomeColumn(orderCaseFileList);
    }

    public List<OrderCaseFile> retrieveOrderCaseFiles(List<Long> orderCaseIds) {
        QueryWrapper<OrderCaseFile> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.in("order_case_id", orderCaseIds);
        return orderCaseFileMapper.selectList(queryWrapper);
    }

    public List<OrderCaseFile> retrieveOrderCaseFiles(Long orderCaseId) {
        QueryWrapper<OrderCaseFile> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("order_case_id", orderCaseId);
        return orderCaseFileMapper.selectList(queryWrapper);
    }

    public void deleteBatch(Collection<String> toRemove) {
        QueryWrapper<OrderCaseFile> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.in("path", toRemove);
        OrderCaseFile orderCaseFile = new OrderCaseFile();
        orderCaseFile.setTimeDeleted(TimeUtils.now());

        orderCaseFileMapper.update(orderCaseFile, queryWrapper);
    }
}
