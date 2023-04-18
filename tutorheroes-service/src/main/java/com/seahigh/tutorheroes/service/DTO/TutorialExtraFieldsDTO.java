package com.seahigh.tutorheroes.service.DTO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/4/17
 * @description
 */
@Data
public class TutorialExtraFieldsDTO {
    private String lessonCount;

    private String includingPlayback;

    private String isFreeAnswer;

    private String isCustomize;

    private String isExplainQuestion;
}
