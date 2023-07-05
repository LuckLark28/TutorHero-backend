package com.seahigh.tutorheroes.payment.DTO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/6/26
 * @description
 */
@Data
public class PaymentQueryDTO {
    private Long timeCreatedFrom;

    private Long timeCreatedTo;

    private Long userId;

    private Integer paymentType;
}
