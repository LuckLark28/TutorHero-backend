package com.seahigh.tutorheroes.service.DTO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/4/17
 * @description
 */
@Data
public class HomeworkExtraFieldsDTO {
    private Integer homeworkCount;

    private Boolean includingOriginal;

    private Boolean includingTutorial;

    private Integer revisionTimes;
}
