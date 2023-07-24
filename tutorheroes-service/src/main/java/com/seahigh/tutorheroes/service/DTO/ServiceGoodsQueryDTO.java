package com.seahigh.tutorheroes.service.DTO;

import lombok.Data;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/18
 * @description
 */
@Data
public class ServiceGoodsQueryDTO {

    private Integer businessType;

    private List<String> applicationCountry;

    private List<Long> courseCategoryId;

    private Integer budgetFrom;

    private Integer budgetTo;

    private Integer deliveryTime;

    private String tutorNickname;

//    private List<String> tutorCountry;

    private String language;

    private List<Long> tutorIds;

    private String searchTags;

    private Integer status;
}
