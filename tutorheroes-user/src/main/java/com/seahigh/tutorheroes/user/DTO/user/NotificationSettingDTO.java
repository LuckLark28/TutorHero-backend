package com.seahigh.tutorheroes.user.DTO.user;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class NotificationSettingDTO {
    @NotNull(message = "需要修改的字段名不能为空")
    private String notificationField;

    @NotNull(message = "需要修改的字段值不能为空")
    private Boolean notificationValue;
}
