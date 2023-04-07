package com.seahigh.tutorheroes.order.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class OrderRate extends BaseModel {
    /**
     * 评论id, 雪花算法生成
     */
    private Long id;

    /**
     * 订单id
     */
    private Long orderId;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价评分
     */
    private Integer score;

    /**
     * 评价图片, 用逗号分隔, 最多 3 张
     */
    private String images;

    // TODO 想要加上一些 tag，比如：态度好，教学好，沟通好，态度差，教学差，沟通差
}
