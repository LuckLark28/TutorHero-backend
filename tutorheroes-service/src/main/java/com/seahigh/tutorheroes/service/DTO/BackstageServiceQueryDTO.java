package com.seahigh.tutorheroes.service.DTO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/6/18
 * @description
 */
@Data
public class BackstageServiceQueryDTO {

        private Long timeCreatedFrom;

        private Long timeCreateTo;

        private Integer businessType;

        private Long courseCategoryId;

        private String searchTags;

        private Integer status;

        private Long tutorId;
}
