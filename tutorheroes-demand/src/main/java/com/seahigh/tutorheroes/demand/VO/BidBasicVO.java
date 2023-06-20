package com.seahigh.tutorheroes.demand.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class BidBasicVO extends BaseVO {

        /**
        * 竞标的tutor id
        */
        private Long tutorId;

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
