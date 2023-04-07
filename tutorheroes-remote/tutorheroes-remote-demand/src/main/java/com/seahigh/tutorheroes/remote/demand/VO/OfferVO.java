package com.seahigh.tutorheroes.remote.demand.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OfferVO extends BaseVO {
    /*
     * 报价的 id, 雪花算法生成
     */

    /**
     * 报价的发布者
     */
    private String tutorId;

    /**
     * 报价的需求
     */
    private Long demandId;

    /**
     * 对应的 service
     */
    private Long serviceId;

    /**
     * 报价的价格
     */
    private Double price;

    /**
     * 报价的描述
     */
    private String description;

    /**
     * 交付时间
     */
    private Long timeToDeliver;

    /**
     * 报价状态, 0: 等待成交, 1: 成功成交, 2: 成交失败
     */
    private Integer status;
}
