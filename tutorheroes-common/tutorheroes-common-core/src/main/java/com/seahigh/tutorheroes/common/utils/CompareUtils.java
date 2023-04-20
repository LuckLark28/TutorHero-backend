package com.seahigh.tutorheroes.common.utils;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.vo.BaseVO;

import java.lang.reflect.Field;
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
                if (!Objects.equals(sourceValue, targetValue)) {
                    differentFields.add(declaredField.getName());
                }
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        return differentFields;
    }

    public static void main(String[] args) {
        BaseVO baseVO = new BaseVO();
        baseVO.setTimeCreated(111L);
        baseVO.setTimeUpdated(222L);
        baseVO.setTimeDeleted(333L);

        BaseVO baseVO1 = BeanUtil.copyProperties(baseVO, BaseVO.class);

        baseVO1.setTimeDeleted(444L);

        System.out.println(CompareUtils.checkFieldsEqual(baseVO, baseVO1, "timeCreated", "timeUpdated"));
    }
}
