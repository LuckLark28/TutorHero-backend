package com.seahigh.tutorheroes.business.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/7/3
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ChatMessageVO extends BaseVO {
    private Long fromUserId;

    private Long toUserId;

    private String text;

    private List<AttachmentVO> fileUrls;

    private String messageType;

    private String channelType;

    private String msgUid;

    private Integer readStatus;
}
