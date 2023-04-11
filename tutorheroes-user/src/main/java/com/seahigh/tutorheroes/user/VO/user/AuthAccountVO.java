package com.seahigh.tutorheroes.user.VO.user;

import lombok.Data;

@Data
public class AuthAccountVO {
    /**
     * 用户唯一id
     */
    private Long id;

    private String username;

    /**
     * 状态 1:启用 0:禁用
     */
    private Integer status;

    /**
     * 创建ip
     */
    private String createIp;
}
