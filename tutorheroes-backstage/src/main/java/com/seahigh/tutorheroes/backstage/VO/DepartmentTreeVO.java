package com.seahigh.tutorheroes.backstage.VO;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/25
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DepartmentTreeVO extends BaseModel {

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
     * 部门负责人的名字
     */
    private String managerName;

    /**
     * 上级部门 id
     */
    private Long parentId;

    /**
     * 子部门
     */
    private List<DepartmentTreeVO> children;

    /**
     * 1 正常 0 禁用
     */
    private Integer status;
}
