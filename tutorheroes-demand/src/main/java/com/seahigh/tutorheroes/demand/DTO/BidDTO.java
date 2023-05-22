package com.seahigh.tutorheroes.demand.DTO;

import lombok.Data;

@Data
public class BidDTO {
    /**
     * tutor的竞价，单位 元
     */
    private Float biddingPrice;

    /**
     * 竞价的备注
     */
    private String biddingNote;

    /**
     * 交付时间
     */
    private Long deliveryDate;
}
