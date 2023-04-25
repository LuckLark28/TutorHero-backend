package com.seahigh.tutorheroes.service.VO;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/4/25
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class HomeworkServicePricePackageVO extends ServicePricePackageVO{

    private Integer homeworkCount;

    private Integer revisionTimes;

    private Boolean includingOriginal;

    private Boolean includingTutorial;
}
