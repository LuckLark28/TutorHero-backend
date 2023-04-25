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
public class TutorialServicePricePackageVO extends ServicePricePackageVO{
    private Integer lessonCount;

    /**
     * 包括回放
     */
    private Boolean includingPlayback;

    /**
     * 是否包含答疑
     */
    private Boolean isFreeAnswer;

    /**
     * 是否定制化备课
     */
    private Boolean isCustomize;

    /**
     * 能不能讲题
     */
    private Boolean isExplainQuestion;
}
