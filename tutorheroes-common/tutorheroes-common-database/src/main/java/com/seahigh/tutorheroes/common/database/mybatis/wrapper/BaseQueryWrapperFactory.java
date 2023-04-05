package com.seahigh.tutorheroes.common.database.mybatis.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.model.BaseModel;

public class BaseQueryWrapperFactory<T extends BaseModel> {
    public QueryWrapper<T> getQueryWrapper() {
        QueryWrapper<T> tQueryWrapper = new QueryWrapper<>();
        tQueryWrapper.eq("time_deleted", 0);
        return tQueryWrapper;
    }

}
