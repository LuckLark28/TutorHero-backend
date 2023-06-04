package com.seahigh.tutorheroes.backstage.DTO.ads;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wangyonggang
 * @date 2023/6/1
 * @description
 */
@Data
public class BannerDTO {

    private Long id;

    /**
     * 图片地址
     */
    @NotNull(message = "图片地址不能为空")
    private String imageUrl;

    /**
     * 跳转地址
     */
    @NotNull(message = "跳转地址不能为空")
    private String redirectUrl;

    /**
     * h2 文字标题
     */
    @NotNull(message = "标题不能为空")
    private String title;

    /**
     * h3 文字副标题
     */
    @NotNull(message = "副标题不能为空")
    private String subTitle;

    /**
     * banner 出现的页面
     */
    @NotNull(message = "触发地址不能为空")
    private String triggerUrl;

    /**
     * 出现的排序
     */
    @NotNull(message = "排序不能为空")
    private Integer sort;

    /**
     * status 的 name
     */
    private String status;
}
