package com.seahigh.tutorheroes.order.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import com.seahigh.tutorheroes.order.model.OrderRateReply;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/5
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OrderRateVO extends BaseVO {
    /**
     * 订单id
     */
    private Long orderId;

    /**
     * 客户 id
     */
    private Long customerId;

    private UserPublicVO customerInfo;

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
    private List<Integer> breakdownScore;

    /**
     * 评价图片, 用逗号分隔, 最多 3 张
     */
    private List<String> images;

    private Long replyTo;

    private OrderRateVO tutorReply;

    private Integer rateType;

    private OrderRateVO followUpRate;
}
