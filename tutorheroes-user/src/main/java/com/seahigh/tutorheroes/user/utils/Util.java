package com.seahigh.tutorheroes.user.utils;

import com.seahigh.tutorheroes.security.AuthUserContext;

/**
 * @author wangyonggang
 * @date 2023/5/16
 * @description
 */
public class Util {
    public static Long _userId(Long userId) {
        return userId == null ? AuthUserContext.get().getId() : userId;
    }
}
