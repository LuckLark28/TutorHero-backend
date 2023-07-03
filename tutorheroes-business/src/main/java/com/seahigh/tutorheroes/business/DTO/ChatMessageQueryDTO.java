package com.seahigh.tutorheroes.business.DTO;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wangyonggang
 * @date 2023/7/3
 * @description
 */
@Data
public class ChatMessageQueryDTO {
    @NotNull(message = "fromUserId不能为空")
    Long fromUserId;

    @NotNull(message = "toUserId不能为空")
    Long toUserId;

    @NotNull(message = "开始时间不能为空")
    Long timeFrom;

    @NotNull(message = "结束时间不能为空")
    Long timeTo;
}
