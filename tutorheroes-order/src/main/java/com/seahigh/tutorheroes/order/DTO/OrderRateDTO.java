package com.seahigh.tutorheroes.order.DTO;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/5
 * @description
 */
@Data
public class OrderRateDTO {
//    private Long id;
    /**
     * 订单id
     */
    @NotNull(message = "订单id不能为空")
    private Long orderId;

    @NotNull(message = "客户id不能为空")
    private Long customerId;

    @NotNull(message = "导师id不能为空")
    private Long tutorId;

    @NotNull(message = "服务商品id不能为空")
    private Long serviceGoodsId;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价评分
     */
    @NotNull(message = "评价评分不能为空")
    private Integer score;

    /**
     * 评价细节分数
     */
    @NotEmpty(message = "评价细节分数不能为空")
    private List<Integer> breakdownScore;

    /**
     * 评价图片, 用逗号分隔, 最多 3 张
     */
    private List<String> images;
}
