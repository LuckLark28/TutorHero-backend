package com.seahigh.tutorheroes.payment.VO.wallet;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/6/25
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class WalletAccountVO extends BaseVO {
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
