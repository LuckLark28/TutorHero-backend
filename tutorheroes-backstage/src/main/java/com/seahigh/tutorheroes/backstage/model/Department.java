package com.seahigh.tutorheroes.backstage.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/5/25
 * @description 部门表
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class Department extends BaseModel {
    /**
     * 部门名称
     */
    private String name;

    /**
     * 部门描述
     */
    private String description;

    /**
     * 部门负责人
     */
    private Long managerId;

    /**
     * 上级部门 id
     */
    private Long parentId;

    /**
     * 1 正常 0 禁用
     */
    private Integer status;
}
