package com.seahigh.tutorheroes.remote.service.DTO;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wangyonggang
 * @date 2023/6/6
 * @description
 */
@Data
public class ServiceRateStatisticsDTO {
    /**
     * service goods id
     */
    @NotNull(message = "service goods id can not be null")
    private Long id;

    @NotNull(message = "rate star can not be null")
    private Integer rateStar;

    @NotNull(message = "breakdown1 star can not be null")
    private Integer breakdown1Star;

    @NotNull(message = "breakdown2 star can not be null")
    private Integer breakdown2Star;

    @NotNull(message = "breakdown3 star can not be null")
    private Integer breakdown3Star;

    @NotNull(message = "是否是追评，不能为空")
    private Boolean isSecond;
}
