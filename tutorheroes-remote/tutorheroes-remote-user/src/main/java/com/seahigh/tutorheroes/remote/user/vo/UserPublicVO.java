package com.seahigh.tutorheroes.remote.user.vo;

import lombok.Data;

/**
 * 可以公开的用户信息
 */
@Data
public class UserPublicVO {
    /**
     * 创建时间
     */
    private Long timeCreated;
    /**
     * userId
     */
    private Long id;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 所在国家
     */
    private String country;

    /**
     * 是否是 tutor
     */
    private Boolean isTutor;

}
