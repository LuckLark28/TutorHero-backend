package com.seahigh.tutorheroes.tutor.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;

public class Tutor extends BaseModel {
    /**
     * 其实就是 userUuid, 跟 user 表唯一映射
     */
    private String tutorUuid;

    /**
     * 个人详情
     */
    private String biography;

    /**
     * 能力编码
     */
    private String abilityCode;
}
