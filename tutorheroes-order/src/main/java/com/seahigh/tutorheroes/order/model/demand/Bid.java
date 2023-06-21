package com.seahigh.tutorheroes.order.model.demand;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class Bid extends BaseModel {

    /**
     * 竞标的tutor id
     */
    private Long tutorId;

    /**
     * 竞标的需求 id
     */
    private Long demandId;

    /**
     * 竞标的商品 id
     */
    private Long serviceGoodsId;

    /**
     * tutor的竞价，单位 元
     */
    private BigDecimal biddingPrice;

    /**
     * 竞价的备注
     */
    private String biddingNote;

    /**
     * 交付时间
     */
    private Long deliveryDate;

    /**
     * 竞标状态
     */
    private Integer status;
}
