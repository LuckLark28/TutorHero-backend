package com.seahigh.tutorheroes.common.database.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.model.BaseModel;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;


public class PageUtil<T extends BaseModel, K> {

    private final BaseQueryWrapperFactory<T> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    public QueryWrapper<T> retrievePage(PageDTO pageDTO, K queryDTO) {
        QueryWrapper<T> userQueryWrapper = queryWrapperFactory.getQueryWrapper();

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
            userQueryWrapper.like(v != null, k, v);
        });

        if (pageDTO.getColumns() != null) {

            for (int i = 0; i < pageDTO.getColumns().length; i++) {
                String column = pageDTO.getColumns()[i];
                column = PageDTO.humpConversionUnderscore(column);
                String order = pageDTO.getOrders()[i];
                if (PageDTO.ASC.equals(order)) {
                    userQueryWrapper.orderByAsc(column);
                } else {
                    userQueryWrapper.orderByDesc(column);
                }
            }
        }
        return userQueryWrapper;
    }

}
