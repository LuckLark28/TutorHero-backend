package com.seahigh.tutorheroes.order.access.customOffer;

import com.seahigh.tutorheroes.order.access.mapper.CustomOfferMapper;
import com.seahigh.tutorheroes.order.model.customeOffer.CustomOffer;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/7
 * @description
 */
@Repository
public class CustomOfferAccess {

    @Resource
    private CustomOfferMapper customOfferMapper;


    public CustomOffer createNew(CustomOffer customOffer) {
        customOfferMapper.insert(customOffer);
        return customOffer;
    }

    public CustomOffer retrieveCustomerOffer(Long customOfferId) {
        return customOfferMapper.selectById(customOfferId);
    }

    public List<CustomOffer> retrieveCustomerOfferList(List<Long> customOfferIds) {
        return customOfferMapper.selectBatchIds(customOfferIds);
    }

    public void updateCustomOfferStatus(Long offerId, Integer status) {
        CustomOffer customOffer = new CustomOffer();
        customOffer.setId(offerId);
        customOffer.setStatus(status);
        customOfferMapper.updateById(customOffer);
    }
}
