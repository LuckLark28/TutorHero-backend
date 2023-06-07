package com.seahigh.tutorheroes.remote.service.VO;

import lombok.Data;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/5
 * @description
 */
@Data
public class ServiceRateVO {

    private List<Long> rateCountList;

    private Long totalRateCount;

    private Long totalRateScore;

    private String averageRate;

    private List<String> breakdownRateList;
}
