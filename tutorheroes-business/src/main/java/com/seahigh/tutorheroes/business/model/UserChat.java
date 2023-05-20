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
    // 分钟
    private Integer averageReplyTime;

    // 时间戳
    private Long lastLoginTime;
}
