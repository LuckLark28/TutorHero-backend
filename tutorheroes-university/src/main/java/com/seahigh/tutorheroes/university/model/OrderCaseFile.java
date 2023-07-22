package com.seahigh.tutorheroes.university.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author wangyonggang
 * @date 2023/7/21
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCaseFile extends BaseModel {

    private Long orderCaseId;

    private String path;

}
