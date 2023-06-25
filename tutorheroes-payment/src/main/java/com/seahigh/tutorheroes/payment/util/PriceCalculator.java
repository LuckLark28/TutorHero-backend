package com.seahigh.tutorheroes.payment.util;

import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/6/25
 * @description
 */
@Slf4j
public class PriceCalculator {
    public static BigDecimal getFinalPriceToPay(OrderBasicInfoVO orderBasicInfo) {
        BigDecimal price = new BigDecimal(orderBasicInfo.getPrice());
        BigDecimal serviceFee = new BigDecimal(orderBasicInfo.getServiceFee());
        BigDecimal discountAmount = new BigDecimal(orderBasicInfo.getDiscountAmount());
        BigDecimal finalPrice = price.add(serviceFee).subtract(discountAmount);
        log.info("真实支付价格计算公式 {} + {} - {} = {}", price, serviceFee, discountAmount, finalPrice);
        return finalPrice;
    }
}
