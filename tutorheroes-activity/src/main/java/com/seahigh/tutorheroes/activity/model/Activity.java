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
    private Long orderId;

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
     * @see com.seahigh.tutorheroes.activity.constant.ActivityTypeEnum
     */
    private Integer type;

    /**
     * 发送者的 id
     */
    private Long messageSenderId;
}
