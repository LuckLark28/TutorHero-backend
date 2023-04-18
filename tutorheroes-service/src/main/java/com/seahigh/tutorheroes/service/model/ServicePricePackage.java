package com.seahigh.tutorheroes.service.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/4/17
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ToString(callSuper =true)
public class ServicePricePackage extends BaseModel {
    private Long serviceGoodsId;

    private String name;

    private String detail;

    /**
     * 交付时间，单位是天
     */
    private Integer deliveryTime;


    private BigDecimal price;

    /**
     * 报价的类型, 0 为 basic，1为 standard，2为 premium
     */
    private Integer type;
}
