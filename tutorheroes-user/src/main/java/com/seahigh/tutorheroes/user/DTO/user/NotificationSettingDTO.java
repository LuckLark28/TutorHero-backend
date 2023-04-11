package com.seahigh.tutorheroes.user.DTO.user;

import lombok.Data;

@Data
public class NotificationSettingDTO {
    private String notificationField;

    private Boolean notificationValue;
}
