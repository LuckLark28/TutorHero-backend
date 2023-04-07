package com.seahigh.tutorheroes.service.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ServiceCase extends BaseModel {
    private Long serviceId;

    /**
     * 主图
     */
    private String images;

    private String title;

    private String description;

    /**
     * 服务商品的介绍视频链接
     */
    private String video;
}
