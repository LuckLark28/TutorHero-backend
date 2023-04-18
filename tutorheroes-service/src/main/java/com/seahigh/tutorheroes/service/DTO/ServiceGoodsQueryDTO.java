package com.seahigh.tutorheroes.service.DTO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/4/18
 * @description
 */
@Data
public class ServiceGoodsQueryDTO {

    private Long tutorId;

    private Long courseCategoryId;

    private String[] searchTags;

    private String businessType;

    private Integer status;
}
