package com.seahigh.tutorheroes.service.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class Service extends BaseModel {
    /**
     * 服务商品的 id，用雪花算法生成
     */
    private Long id;

    /**
     * tutorUuid, 其实本质是一个 userUuid
     */
    private String tutorUuid;

    /**
     * 能力的标题
     */
    private String title;

    /**
     * 能力的描述
     */
    private String description;

    /**
     * 服务商品的类目，比如：语言，数学，科学，艺术，商科，社科，工科，计算机，其他
     * TODO 类目的逻辑需要再讨论
     */
    private String type;

    /**
     * 服务商品的价格
     */
    private Double price;

    /**
     * 服务商品的主图, 用逗号分割，最多5张
     */
    private String mainImage;

    /**
     * 服务商品的介绍视频
     */
    private String video;

}
