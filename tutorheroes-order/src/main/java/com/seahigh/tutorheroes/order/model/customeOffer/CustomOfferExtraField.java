package com.seahigh.tutorheroes.order.model.customeOffer;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/5/7
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CustomOfferExtraField extends BaseModel {
    private Long customOfferId;

    private String fieldKey;

    private String fieldValue;
}
