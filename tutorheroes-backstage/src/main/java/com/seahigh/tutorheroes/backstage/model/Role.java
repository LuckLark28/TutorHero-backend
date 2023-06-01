package com.seahigh.tutorheroes.backstage.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/5/25
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class Role extends BaseModel {
    /**
     * 角色名
     */
    private String name;

    /**
     * 角色描述
     */
    private String description;

    /**
     * 所属部门
     */
    private Long departmentId;

    /**
     * 权限编码
     */
    private String permission;

    /**
     * 1 正常 0 禁用
     */
    private Integer status;
}
