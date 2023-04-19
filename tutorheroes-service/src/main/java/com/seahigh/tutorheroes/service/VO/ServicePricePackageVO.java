package com.seahigh.tutorheroes.service.VO;

import lombok.Data;

import java.math.BigDecimal;
import java.util.HashMap;

/**
 * @author wangyonggang
 * @date 2023/4/17
 * @description
 */
@Data
public class ServicePricePackageVO {
    private String id;

    private String serviceGoodsId;

    private String name;

    private String detail;

    private Integer deliveryTime;

    private String price;

    private Integer type;

//    private HashMap<String, Object> extraFields;
}
