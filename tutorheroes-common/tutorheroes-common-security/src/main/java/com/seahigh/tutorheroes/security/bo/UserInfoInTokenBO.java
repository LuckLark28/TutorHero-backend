package com.seahigh.tutorheroes.security.bo;

import lombok.Data;

@Data
public class UserInfoInTokenBO {
    /**
     * 全局唯一 用户 uuid
     */
    private Long id;


    /**
     * 是否是 tutor
     */
    private boolean isTutor;

    /**
     * 系统类型
     * @see com.seahigh.tutorheroes.common.constants.SystemTypeEnum
     */
    private Integer sysType;

}
