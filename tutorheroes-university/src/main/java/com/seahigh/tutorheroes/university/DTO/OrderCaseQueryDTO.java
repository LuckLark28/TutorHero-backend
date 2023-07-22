package com.seahigh.tutorheroes.university.DTO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/7/21
 * @description
 */
@Data
public class OrderCaseQueryDTO {

    private Long tutorId;

    private Integer businessType;

    private Long universityId;

    private Long courseCategoryId;

    private String lot;

    private Integer status;

}
