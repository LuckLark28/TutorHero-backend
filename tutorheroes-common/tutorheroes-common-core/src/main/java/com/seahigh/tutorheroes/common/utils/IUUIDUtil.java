package com.seahigh.tutorheroes.common.utils;

import java.util.UUID;

/**
 * @author wangyonggang
 * @date 2023/6/29
 * @description
 */
public class IUUIDUtil {

    public static String generateUUID() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
