package com.seahigh.tutorheroes.user.model.user;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/6/13
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserInvitationLog extends BaseModel {
    /*
    id 是 被邀请人的 id，因为一个人只能被邀请一次
     */

    private Long inviterId;

}
