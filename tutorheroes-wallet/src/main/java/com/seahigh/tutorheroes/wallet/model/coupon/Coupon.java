package com.seahigh.tutorheroes.wallet.model.coupon;

import com.seahigh.tutorheroes.common.database.model.BaseModel;

/**
 * @author wangyonggang
 * @date 2023/6/21
 * @description
 */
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
