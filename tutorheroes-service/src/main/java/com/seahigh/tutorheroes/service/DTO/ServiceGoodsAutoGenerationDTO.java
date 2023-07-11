package com.seahigh.tutorheroes.service.DTO;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/7/9
 * @description
 */
@Data
public class ServiceGoodsAutoGenerationDTO {
    @NotNull(message = "专业方向不能为空")
    private Long courseCategoryId;

    @NotNull(message = "业务类型不能为空")
    private Integer businessType;

    @NotNull(message = "服务商品的图片不能为空")
    private String imagePath;

}
