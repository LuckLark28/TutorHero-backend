package com.seahigh.tutorheroes.backstage.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/6/2
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BannerVO extends BaseVO {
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
     * 正常 、 禁用
     */
    private String status;
}
