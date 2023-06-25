package com.seahigh.tutorheroes.remote.service.VO;

import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/4/18
 * @description
 */
@Data
public class ServiceGoodsBasicInfoVO {

    private Long id;

    private String title;

    private String tutorId;

    /**
     * tutor 的基础信息
     */
    private TutorBasicInfoVO tutorBasicInfo;

    private Long courseCategoryId;

    /**
     * 服务商品的类目
     */
    private String courseCategoryChineseName;

    /**
     * 主图
     */
    private String image;

    private Long rateCount;

    private String averageRate;

    private String price;

    private Integer status;

    private String businessType;

}
