package com.seahigh.tutorheroes.payment.model.wallet;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/6/29
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TopUpOrder extends BaseModel {

    private Long userId;

    private BigDecimal amount;

    private Integer status;

}
