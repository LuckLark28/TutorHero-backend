package com.seahigh.tutorheroes.service.VO;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/4/19
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ApplicationServicePricePackageVO extends ServicePricePackageVO {
    private Integer personalStatementCount;

    private Integer resumeCount;

    private Integer recommendLetterCount;

    private Integer researchProposalCount;

    private Boolean includingDraft;

    private Integer revisionTimes;

    private String[] country;

    private String[] degree;
}
