package com.seahigh.tutorheroes.user.VO;

import lombok.Data;

/**
 * 可以公开的用户信息
 */
@Data
public class UserPublicVO {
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
     * is_tutor
     */
    private Boolean isTutor;
}
