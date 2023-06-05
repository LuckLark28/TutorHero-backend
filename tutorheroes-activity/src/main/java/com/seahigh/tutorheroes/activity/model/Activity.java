package com.seahigh.tutorheroes.activity.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class Activity extends BaseModel {
    /*
     * 订单日志 id, 雪花算法生成
     */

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
    private String attachments;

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
