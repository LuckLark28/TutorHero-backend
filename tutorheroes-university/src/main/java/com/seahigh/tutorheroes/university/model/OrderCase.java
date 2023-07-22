package com.seahigh.tutorheroes.university.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/7/20
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OrderCase extends BaseModel {

    private String description;

    private Long tutorId;

    private Integer businessType;

    private Long universityId;

    private Long courseCategoryId;

    private String lot;

    private Integer status;

}
