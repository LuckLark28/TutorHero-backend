package com.seahigh.tutorheroes.user.DTO;

import lombok.Data;

/**
 * 用户可以主动修改的信息
 */
@Data
public class UserPublicDTO {
    /**
     * userUuid
     */
    private String userUuid;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 用户的姓名
     */
    private String name;
}
