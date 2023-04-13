package com.seahigh.tutorheroes.university.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author wangyonggang
 * @date 2023/4/12
 * @description
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper =true)
public class CourseCategory extends BaseModel {

    /**
     * 课程类别会有层级关系
     * 比如 语言 > 英语 > 雅思
     */
    private Long parentId;

    private String chineseName;

    private String englishName;

    private String description;

    /**
     * 层级
     */
    private Integer level;

}
