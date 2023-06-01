package com.seahigh.tutorheroes.service.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;
import java.util.Map;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper =true)
@Data
public class ServiceGoodsVO extends BaseVO {
    private String title;

    private String description;

    /**
     * tutor 的id
     */
    private String tutorId;

    /**
     * 服务商品的类目 id
     */
    private String courseCategoryId;

    /**
     * 服务商品的类目
     */
    private CourseCategoryVO courseCategory;

    /**
     * 主图
     */
    private List<String> images;

    /**
     * 服务商品的介绍视频链接
     */
    private String video;

    private Long rateCount;

    private Float averageRate;

    private List<String> searchTags;

    private String businessType;

    private Map<String, ServicePricePackageVO> pricePackages;

    private String status;
}
