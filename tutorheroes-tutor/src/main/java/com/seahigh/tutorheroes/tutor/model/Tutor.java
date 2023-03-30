package com.seahigh.tutorheroes.tutor.model;

import com.seahigh.tutorheroes.common.model.BaseModel;

public class Tutor extends BaseModel {
    /**
     * id
     */
    private Long id;

    /**
     * 用户uuid, 每个 tutor 前提也是一个普通用户
     */
    private String userUuid;

    /**
     * 个人详情
     */
    private String biography;

    /**
     * 能力编码
     */
    private String abilityCode;
}
