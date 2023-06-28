package com.seahigh.tutorheroes.payment.model.wallet;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/5/17
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class WalletAccount extends BaseModel {
    /*
    id 是 user id
     */

    /**
     * 账户余额
     */
    private BigDecimal balance;

//    /**
//     * 可提现余额
//     */
//    private BigDecimal withdrawableBalance;

    /**
     * 商家 押金
     */
    private BigDecimal deposit;

    /**
     * 冷静期金额
     */
    private BigDecimal coolingOff;

}
