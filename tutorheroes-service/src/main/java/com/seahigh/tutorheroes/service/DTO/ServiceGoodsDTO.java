package com.seahigh.tutorheroes.service.DTO;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @author wangyonggang
 * @date 2023/4/17
 * @description
 */
@Data
public class ServiceGoodsDTO {
    private Long id;

    @NotNull(message = "title 不能为空")
    private String title;

    private Long tutorId;

    @NotNull(message = "专业类别不能为空")
    private Long courseCategoryId;

    @NotNull(message = "搜索关键词不能为空")
    private String[] searchTags;

    @NotNull(message = "业务类型不能为空")
    private String businessType;

    @NotNull(message = "价格套餐不能为空")
    private Map<String, ServicePricePackageDTO> pricePackage;

    @NotNull(message = "服务商品的描述不能为空")
    private String description;

    @NotNull(message = "服务商品的主图不能为空")
    private String[] images;
}
