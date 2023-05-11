package com.seahigh.tutorheroes.business.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;

/**
 * @author wangyonggang
 * @date 2023/5/9
 * @description
 */
public class UserChatVO extends BaseVO {
    private String userId;

    // 分钟
    private Integer averageReplyTime;

    // 时间戳
    private Long lastLoginTime;
}
