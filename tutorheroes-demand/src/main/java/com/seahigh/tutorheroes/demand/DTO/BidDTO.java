package com.seahigh.tutorheroes.demand.DTO;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class BidDTO {
    /**
     * tutor的竞价，单位 元
     */
    @NotNull(message = "biddingPrice不能为空")
    private BigDecimal biddingPrice;

    /**
     * 竞标的需求 id
     */
    @NotNull(message = "demandId不能为空")
    private Long demandId;

    /**
     * 竞价的备注
     */
    @NotNull(message = "biddingNote不能为空")
    private String biddingNote;

    /**
     * 交付时间
     */
    @NotNull(message = "deliveryDateStart不能为空")
    private Long deliveryDate;
}
