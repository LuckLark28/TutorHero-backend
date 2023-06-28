package com.seahigh.tutorheroes.remote.payment.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public abstract class Coupon extends BaseModel {
    /**
     * 券的名称
     */
    private String name;

    /**
     * 券的描述
     */
    private String description;
}
