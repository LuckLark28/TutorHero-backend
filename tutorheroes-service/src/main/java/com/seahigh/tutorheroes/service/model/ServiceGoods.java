package com.seahigh.tutorheroes.service.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceGoods extends BaseModel {
    /**
     * tutorId, 其实本质是一个 userId
     */
    private Long tutorId;

    /**
     * 服务商品的标题
     */
    private String title;

    /**
     * 服务商品的描述
     */
    private String description;

    /**
     * 服务商品的类目，比如：语言，数学，科学，艺术，商科，社科，工科，计算机，其他
     */
    private Long courseCategoryId;

    /**
     * 服务商品的主图, 用逗号分割，最多5张
     */
    private String images;

    /**
     * 服务商品的介绍视频
     */
    private String video;

    /**
     * 搜索关键词, 逗号分割
     */
    private String searchTags;

    /**
     * 服务商品的类型
     */
    private Integer businessType;

    /**
     * 服务商品的状态
     * 0 -> 未上架 1-> 已上架 2 -> 审核通过 3 -> 审核驳回
     */
    private Integer status;
}
