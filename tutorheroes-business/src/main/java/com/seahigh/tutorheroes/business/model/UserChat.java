package com.seahigh.tutorheroes.business.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/5/9
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserChat extends BaseModel {
    // id 就是 userId

    // 分钟
    private Integer averageReplyTime;

    // 时间戳
    private Long lastLoginTime;

    // 上次登录地方的 ip
    private String lastLoginIp;

    // 上次登录地方的 时区 timezoneOffset, 以分钟为单位，比如 东八区是 480，即时区为 +8
    private Integer timezoneOffset;
}
