package com.seahigh.tutorheroes.order.DTO.demand;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class BidDTO {
    /**
     * tutor的竞价，单位 元
     */
    @NotNull(message = "竞标价格不能为空")
    private BigDecimal biddingPrice;

    /**
     * 竞标的需求 id
     */
    @NotNull(message = "竞标的需求不能为空")
    private Long demandId;

    @NotNull(message = "竞标的商品不能为空")
    private Long serviceGoodsId;

    /**
     * 竞价的备注
     */
    @NotNull(message = "竞标描述不能为空")
    private String biddingNote;

    /**
     * 交付时间
     */
    @NotNull(message = "交付时间不能为空")
    private Long deliveryDate;
}
