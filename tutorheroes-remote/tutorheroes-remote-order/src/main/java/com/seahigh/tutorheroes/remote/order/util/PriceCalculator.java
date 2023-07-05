package com.seahigh.tutorheroes.remote.order.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author wangyonggang
 * @date 2023/7/5
 * @description
 */
public class PriceCalculator {
    public static final BigDecimal SERVICE_FEE_RATE = BigDecimal.valueOf(.05);
    public static final BigDecimal COMMISSION_RATE = BigDecimal.valueOf(.2);

    public static BigDecimal calculateServiceFee(BigDecimal price) {
        // 5% 的服务费
        return price.multiply(SERVICE_FEE_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateTutorIncome(BigDecimal price) {
        // 抽取 20% 手续费
        BigDecimal commission = price.multiply(COMMISSION_RATE).setScale(2, RoundingMode.HALF_UP);
        return price.subtract(commission);
    }
}
