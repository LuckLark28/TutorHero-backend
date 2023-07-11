package com.seahigh.tutorheroes.common.database.mybatis.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

/**
 * mybatis-plus insert update 默认字段处理类</br>
 */
@Component
public class MetaObjectHandlerConfig implements MetaObjectHandler {

    /**
     * 通用insert处理
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        Long now = TimeUtils.now();
        setFieldValByName("timeCreated", now, metaObject);
        setFieldValByName("timeUpdated", 0L, metaObject);
        setFieldValByName("timeDeleted", 0L, metaObject);
    }

    /**
     * 通用update处理
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        Long now = TimeUtils.now();
        setFieldValByName("timeUpdated", now, metaObject);
    }

}
