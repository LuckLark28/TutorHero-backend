package com.seahigh.tutorheroes.order.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class OrderRate extends BaseModel {
    /**
     * 订单 id
     */
    private Long orderId;

    /**
     * 服务商品 id
     */
    private Long serviceGoodsId;

    /**
     * tutor id
     */
    private Long tutorId;

    /**
     * 客户 id
     */
    private Long customerId;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价评分
     */
    private Integer score;

    /**
     * 评价细节分数, 逗号分隔
     */
    private String breakdownScore;

    /**
     * 评价图片, 用逗号分隔, 最多 3 张
     */
    private String images;

    /**
     * 回复评价的 id
     */
    private Long replyTo;

    /**
     * 用户评论还是默认好评, 0: 默认好评, 1: 用户评论， 2: 用户追评
     */
    private Integer rateType;
}
