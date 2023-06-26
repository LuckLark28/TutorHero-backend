package com.seahigh.tutorheroes.order.DTO;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/6/25
 * @description
 */
@Data
public class CreateOrderDTO {
    private Long offerId;

    private Long couponUserMapId;
}
