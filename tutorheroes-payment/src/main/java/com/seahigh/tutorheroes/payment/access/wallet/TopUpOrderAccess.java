package com.seahigh.tutorheroes.payment.access.wallet;

import com.seahigh.tutorheroes.payment.access.mapper.wallet.TopUpOrderMapper;
import com.seahigh.tutorheroes.payment.constant.wallet.TopUpOrderStatusEnum;
import com.seahigh.tutorheroes.payment.model.wallet.TopUpOrder;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/6/29
 * @description
 */
@Repository
public class TopUpOrderAccess {
    @Resource
    private TopUpOrderMapper topUpOrderMapper;

    public TopUpOrder create(TopUpOrder topUpOrder) {
        topUpOrderMapper.insert(topUpOrder);
        return topUpOrder;
    }

    public TopUpOrder retrieveById(Long topUpOrderId) {
        return topUpOrderMapper.selectById(topUpOrderId);
    }

    public Boolean updateTopUpOrderStatus(Long topUpOrderId, TopUpOrderStatusEnum topUpOrderStatusEnum) {
        TopUpOrder topUpOrder = new TopUpOrder();
        topUpOrder.setId(topUpOrderId);
        topUpOrder.setStatus(topUpOrderStatusEnum.getValue());
        return topUpOrderMapper.updateById(topUpOrder) > 0;
    }
}
