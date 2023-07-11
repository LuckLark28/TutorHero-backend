package com.seahigh.tutorheroes.service.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author wangyonggang
 * @date 2023/6/5
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
public class ServiceRateStatistics extends BaseModel {
    // id 是 serviceGoods id

    private Long tutorId;

    private Long totalRateCount;

    private Long oneStarCount;

    private Long twoStarCount;

    private Long threeStarCount;

    private Long fourStarCount;

    private Long fiveStarCount;

    private Long breakdown1Total;

    private Long breakdown2Total;

    private Long breakdown3Total;

    private Integer businessType;
}
