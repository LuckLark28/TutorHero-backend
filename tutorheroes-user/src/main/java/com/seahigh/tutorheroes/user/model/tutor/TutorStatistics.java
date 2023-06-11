package com.seahigh.tutorheroes.user.model.tutor;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/6/6
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TutorStatistics extends BaseModel {
    /*
     * id 就是 tutor id
     * 总成交订单数 = offerAcceptedCount + bidAcceptedCount = deliverOnTimeCount + deliverDelayCount + orderRefundCount + 进行中订单
     */

    /**
     * 发起报价数
     */
    private Integer customOfferCount;

    /**
     * 接受报价数
     */
    private Integer offerAcceptedCount;

    /**
     * 发起投标数
     */
    private Integer bidCount;

    /**
     * 接受投标数
     */
    private Integer bidAcceptedCount;

    /**
     * 订单按时交付数
     */
    private Integer deliverOnTimeCount;

    /**
     * 订单延期交付数
     */
    private Integer deliverDelayCount;

    /**
     * 订单退单数
     */
    private Integer orderRefundCount;

    /**
     * 累计收入
     */
    private BigDecimal totalIncome;

    /**
     * tutor 等级
     */
    private Integer level;

}
