package com.seahigh.tutorheroes.order.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/6/5
 * @description 订单评论的回复
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OrderRateReply extends BaseModel {
    private Long orderId;

    private Long replyTo;

    private String content;

    /**
     * 评价图片, 用逗号分隔, 最多 3 张
     */
    private String images;
}
