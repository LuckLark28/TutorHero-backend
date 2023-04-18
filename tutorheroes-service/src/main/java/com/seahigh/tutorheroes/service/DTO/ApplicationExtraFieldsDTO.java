package com.seahigh.tutorheroes.service.DTO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/4/17
 * @description
 */
@Data
public class ApplicationExtraFieldsDTO {
    private Integer personalStatementCount;

    private Integer resumeCount;

    private Integer recommendLetterCount;

    private Integer researchProposalCount;

    private Boolean includingDraft;

    private Integer revisionTimes;
}
