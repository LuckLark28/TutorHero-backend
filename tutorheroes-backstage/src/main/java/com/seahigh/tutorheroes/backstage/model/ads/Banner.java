package com.seahigh.tutorheroes.backstage.model.ads;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/6/1
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class Banner extends BaseModel {
    /**
     * 图片地址
     */
    private String imageUrl;

    /**
     * 跳转地址
     */
    private String redirectUrl;

    /**
     * h2 文字标题
     */
    private String title;

    /**
     * h3 文字副标题
     */
    private String subTitle;

    /**
     * banner 出现的页面
     */
    private String triggerUrl;

    /**
     * 出现的排序
     */
    private Integer sort;

    /**
     * 1 正常 0 禁用
     */
    private Integer status;
}
