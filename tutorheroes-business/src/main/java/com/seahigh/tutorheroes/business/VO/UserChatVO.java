package com.seahigh.tutorheroes.business.VO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/5/9
 * @description
 */
@Data
public class UserChatVO {
    private Long id;

    // 分钟
    private Integer averageReplyTime;

    // 时间戳
    private Long lastLoginTime;

    // 所在国家
    private String country;

    private Integer timezoneOffset;
}
