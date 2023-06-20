package com.seahigh.tutorheroes.business.DTO;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wangyonggang
 * @date 2023/6/9
 * @description
 */
@Data
public class NotificationDTO {

    @NotNull(message = "发送者不能为空")
    private String targetId;

    @NotNull(message = "接收者不能为空")
    private String messageContent;
}
