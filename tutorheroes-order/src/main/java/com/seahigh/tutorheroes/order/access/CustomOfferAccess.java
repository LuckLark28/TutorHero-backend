package com.seahigh.tutorheroes.order.access;

import com.seahigh.tutorheroes.order.access.mapper.CustomOfferMapper;
import com.seahigh.tutorheroes.order.model.CustomOffer;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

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
}
