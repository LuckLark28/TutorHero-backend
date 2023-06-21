package com.seahigh.tutorheroes.order.model.customeOffer;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/5/7
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CustomOffer extends BaseModel {
    private Long serviceGoodsId;

    private Long targetUserId;

    private Long timeToDeliver;

    private BigDecimal price;

    private String description;

    private Integer businessType;

    /**
     * 0 -> 有效, 1 -> 被接受, 2 -> 超时失效
     */
    private Integer status;
}
