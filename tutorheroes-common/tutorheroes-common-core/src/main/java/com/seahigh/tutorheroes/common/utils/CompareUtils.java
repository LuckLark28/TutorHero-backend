package com.seahigh.tutorheroes.common.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ArrayUtil;
import com.seahigh.tutorheroes.common.vo.BaseVO;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/4/20
 * @description
 */
public class CompareUtils {
    public static<T> List<String> checkFieldsEqual(T source, T target, String... toCheckFields) {
        if (source.getClass() != target.getClass()) {
            throw new IllegalArgumentException("source and target must be the same class");
        }
        List<String> toCheckFieldsList = Arrays.asList(toCheckFields);

        Field[] declaredFields = source.getClass().getDeclaredFields();

        Set<Field> declaredFieldsSet = Arrays.stream(declaredFields)
                                                    .filter(field -> toCheckFieldsList.contains(field.getName()))
                                                    .collect(Collectors.toSet());

        List<String> differentFields = new ArrayList<>();
        for (Field declaredField : declaredFieldsSet) {
            declaredField.setAccessible(true);
            try {
                Object sourceValue = declaredField.get(source);
                Object targetValue = declaredField.get(target);
                // decimal 的比较是特殊的
                if (sourceValue instanceof BigDecimal) {
                    if (((BigDecimal) sourceValue).compareTo((BigDecimal) targetValue) != 0) {
                        differentFields.add(declaredField.getName());
                    }
                } else if (sourceValue instanceof String[]) {
                    if (!(ArrayUtil.equals(sourceValue, targetValue))) {
                        differentFields.add(declaredField.getName());
                    }
                } else if (!Objects.equals(sourceValue, targetValue)) {
                    differentFields.add(declaredField.getName());
                }
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        return differentFields;
    }

    public static void main(String[] args) {
        BigDecimal bigDecimal = new BigDecimal("123");
        BigDecimal bigDecimal2 = new BigDecimal("123.00");
        System.out.println(bigDecimal.compareTo(bigDecimal2) == 0);
//        BaseVO baseVO = new BaseVO();
//        baseVO.setTimeCreated(111L);
//        baseVO.setTimeUpdated(222L);
//        baseVO.setTimeDeleted(333L);
//
//        BaseVO baseVO1 = BeanUtil.copyProperties(baseVO, BaseVO.class);
//
//        baseVO1.setTimeDeleted(444L);
//
//        System.out.println(CompareUtils.checkFieldsEqual(baseVO, baseVO1, "timeCreated", "timeUpdated"));
    }
}
