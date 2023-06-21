package com.seahigh.tutorheroes.order.VO.demand;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class BidVO extends BaseVO{

        /**
        * 竞标的tutor id
        */
        private Long tutorId;

        /**
        * 竞标的需求
        */
        private DemandBasicVO demand;

        /**
        * tutor的竞价，单位 元
        */
        private String biddingPrice;

        /**
        * 竞价的备注
        */
        private String biddingNote;

        /**
        * 交付时间
        */
        private Long deliveryDate;

}
