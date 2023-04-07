package com.seahigh.tutorheroes.service.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import com.seahigh.tutorheroes.remote.tutor.VO.TutorBasicInfoVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ServiceVO extends BaseVO {
    private Long id;

    private String tutorUuid;

    /**
     * 主图
     */
    private List<String> images;

    private String title;

    private String description;

    /**
     * 服务商品的类目，比如：语言，数学，科学，艺术，商科，社科，工科，计算机，其他
     */
    private String type;

    private Double price;

    /**
     * 服务商品的介绍视频链接
     */
    private String video;

    private TutorBasicInfoVO tutorBasicInfoVO;

    private Long rateCount;

    private Float averageRate;

}
