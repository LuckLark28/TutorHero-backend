package com.seahigh.tutorheroes.service.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/17
 * @description
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApplicationExtraFieldsDTO {
    private Integer personalStatementCount;

    private Integer resumeCount;

    private Integer recommendLetterCount;

    private Integer researchProposalCount;

    private Boolean includingDraft;

    private Integer revisionTimes;

    private List<String> country;

    private List<String> degree;
}
