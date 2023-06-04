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
public class Popover extends BaseModel {
    /**
     * 图片地址
     */
    private String imageUrl;

    /**
     * 跳转地址
     */
    private String linkUrl;

    /**
     * 触发的 URL
     */
    private String triggerUrl;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 1 正常 0 禁用
     */
    private Integer status;
}
