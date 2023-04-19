package com.seahigh.tutorheroes.user.model.tutor;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
public class Tutor extends BaseModel {
    /**
     * 雪花算法生成的id 作为主键，其实就是 user id, 跟 user 表唯一映射
     */
    private Long id;

    /**
     * 真实姓名
     */
    private String name;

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
     * Tutor 等级, 0, 1, 2
     */
    private Integer level;

    /**
     * Tutor 状态 1:完成个人profile的填写, 2: 完成自己学历背景, 3: 注册成功, 0:禁用
     */
    private Integer status;
}
