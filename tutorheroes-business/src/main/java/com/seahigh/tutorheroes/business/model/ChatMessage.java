package com.seahigh.tutorheroes.business.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/7/2
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ChatMessage extends BaseModel {
    private Long fromUserId;

    private Long toUserId;

    private String content;

    private String objectName;

    private String channelType;

    private String msgUid;

    private Integer readStatus;
}
