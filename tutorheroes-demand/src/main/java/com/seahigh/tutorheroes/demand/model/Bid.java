package com.seahigh.tutorheroes.demand.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Bid extends BaseModel {
    /**
     * 雪花算法生成的id 作为主键
     */
    private Long id;

    /**
     * 竞标的tutor id
     */
    private Long tutorId;

    /**
     * 竞标的需求 id
     */
    private Long demandId;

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
