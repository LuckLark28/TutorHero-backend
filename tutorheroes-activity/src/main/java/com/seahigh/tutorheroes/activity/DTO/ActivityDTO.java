package com.seahigh.tutorheroes.activity.DTO;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/4
 * @description
 */
@Data
public class ActivityDTO {
    private Long id;

    /**
     * 订单id
     */
    @NotNull(message = "订单id不能为空")
    private String orderId;

    /**
     * 标题
     */
    private String title;

    /**
     * 交付记录 内容
     */
    @NotNull(message = "交付记录内容不能为空")
    private String content;

    /**
     * 交付记录 附件的url，最多3个，用逗号分割
     */
    private List<String> attachments;

    @NotNull(message = "日志类型不能为空")
    private Integer type;

    /**
     * 发送者的 id
     */
    private Long messageSenderId;
}
