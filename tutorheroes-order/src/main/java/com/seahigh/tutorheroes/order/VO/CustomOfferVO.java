package com.seahigh.tutorheroes.order.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * @author wangyonggang
 * @date 2023/5/7
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CustomOfferVO extends BaseVO {
    private String serviceGoodsId;

    private ServiceGoodsBasicInfoVO serviceGoodsBasicInfo;

    private Long demandId;

    private String targetUserId;

    private Long timeToDeliver;

    private String price;

    private String description;

    private String businessType;

    private Map<String, String> extraFields;

    private String status;
}
