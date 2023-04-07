package com.seahigh.tutorheroes.tutor.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Tutor extends BaseModel {
    /**
     * 其实就是 userId, 跟 user 表唯一映射
     */
    private Long tutorId;

    /**
     * 个人详情
     */
    private String biography;

    /**
     * 能力编码, 由 16 进制编码组成
     */
    private String abilityCode;

    /**
     * 可以使用语言, 中文，用逗号分割
     */
    private String languages;

    /**
     * Tutor 等级
     */
    private String level;
}
