package com.seahigh.tutorheroes.activity.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/4
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ActivityVO extends BaseVO {
    /**
     * 订单 id
     */
    private String orderId;

    /**
     * 标题
     */
    private String title;

    /**
     * 日志内容
     */
    private String content;

    /**
     * 内容的附件, 用逗号分隔，最多 3 个文件
     */
    private List<String> attachments;

    /**
     * TODO 重新再看
     * 日志类型, 1: 订单创建, 2: 订单支付, 3: 交付记录, 4: 视频会议, 5: 订单退款, 6: revision
     */
    private Integer type;

    /**
     * 发送者的 id
     */
    private Long messageSenderId;
}
