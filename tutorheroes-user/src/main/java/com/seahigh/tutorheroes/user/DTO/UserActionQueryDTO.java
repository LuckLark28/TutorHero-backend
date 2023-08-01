package com.seahigh.tutorheroes.user.DTO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/8/1
 * @description
 */
@Data
public class UserActionQueryDTO {

    private Long userId;

    private String nickname;

    private String ip;

    private Long timeCreatedFrom;

    private Long timeCreatedTo;

}
