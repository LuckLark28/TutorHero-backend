package com.seahigh.tutorheroes.remote.business.DTO;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/14
 * @description
 */
@Data
public class ServiceGoodsNotificationDTO {
    @NotNull(message = "商品id不能为空")
    private Long id;

    @NotNull(message = "商品标题不能为空")
    private String title;

    @NotNull(message = "搜索关键词不能为空")
    private String searchTags;

    @NotNull(message = "商品图片不能为空")
    private String imageUrl;

    @NotNull(message = "商品业务类型不能为空")
    private String businessType;

}
