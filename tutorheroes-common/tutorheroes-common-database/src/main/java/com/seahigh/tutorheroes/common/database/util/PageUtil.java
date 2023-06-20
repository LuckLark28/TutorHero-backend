package com.seahigh.tutorheroes.common.database.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.model.BaseModel;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;

public class PageUtil<T extends BaseModel, K> {

    private static final Logger log = LoggerFactory.getLogger(PageUtil.class);

    private final BaseQueryWrapperFactory<T> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    public QueryWrapper<T> retrievePage(PageDTO pageDTO, K queryDTO) {
        QueryWrapper<T> queryWrapper = queryWrapperFactory.getQueryWrapper();

        Class<?> clazz = queryDTO.getClass();
        Field[] fields = clazz.getDeclaredFields();
        HashMap<String, Object> methodMap = new HashMap<>();
        for (Field field: fields) {
            String name = field.getName();
            String dbName = PageDTO.humpConversionUnderscore(name);
            try {
                Method getMethod = queryDTO.getClass().getMethod("get" + name.substring(0, 1).toUpperCase() + name.substring(1));
                methodMap.put(dbName, getMethod.invoke(queryDTO));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        methodMap.forEach((k, v) -> {
            if (v != null) {
                if (k.endsWith("_from") && v instanceof Long) {
                    queryWrapper.ge(k.substring(0, k.length() - 5), v);
                } else if (k.endsWith("_to") && v instanceof Long) {
                    queryWrapper.le(k.substring(0, k.length() - 3), v);
                } else if (v instanceof List) {
                    queryWrapper.in(k, (List<?>) v);
                } else if (k.endsWith("_id") || k.equals("id")) {
                    queryWrapper.eq(k, v);
                } else if (!(v instanceof String)) {
                    queryWrapper.eq(k, v);
                } else {
                    queryWrapper.like(k, v);
                }
            }
        });

        if (pageDTO.getColumns() != null) {
            for (int i = 0; i < pageDTO.getColumns().length; i++) {
                String column = pageDTO.getColumns()[i];
                column = PageDTO.humpConversionUnderscore(column);
                String order = pageDTO.getOrders()[i];
                if (PageDTO.ASC.equals(order)) {
                    queryWrapper.orderByAsc(column);
                } else {
                    queryWrapper.orderByDesc(column);
                }
            }
        }
        return queryWrapper;
    }
    // 辅助函数，用于映射查询参数到实际的数据库字段
    private String mapToActualField(String fieldName) {
        if (fieldName.contains("start") || fieldName.contains("end")) {
            return fieldName.substring(0, fieldName.lastIndexOf('_'));
        } else if (fieldName.contains("min") || fieldName.contains("max")) {
            return fieldName.substring(0, fieldName.lastIndexOf('_'));
        } else {
            return fieldName;
        }
    }
}
