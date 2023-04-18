package com.seahigh.tutorheroes.service.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author wangyonggang
 * @date 2023/4/17
 * @description ServicePricePackage 的 extra 字段
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ToString(callSuper =true)
public class PricePackageField extends BaseModel {
    private Long pricePackageId;

    private String fieldCode;

    private String fieldValue;
}
