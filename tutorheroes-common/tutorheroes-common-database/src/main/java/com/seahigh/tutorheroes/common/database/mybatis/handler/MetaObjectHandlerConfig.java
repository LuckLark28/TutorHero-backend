package com.seahigh.tutorheroes.common.database.mybatis.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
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
        Long now = System.currentTimeMillis() / 1000;
        setFieldValByName("timeCreated", now, metaObject);
        setFieldValByName("timeUpdated", now, metaObject);
    }

    /**
     * 通用update处理
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        Long now = System.currentTimeMillis() / 1000;
        setFieldValByName("timeUpdated", now, metaObject);
    }

}
