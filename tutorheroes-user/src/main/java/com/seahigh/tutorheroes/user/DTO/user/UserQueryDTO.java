package com.seahigh.tutorheroes.user.DTO.user;

import lombok.Data;

/**
 * 后台筛选用户会传递的参数
 */
@Data
public class UserQueryDTO {
    /**
     * user id
     */
    private Long userId;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 微信 open_id
     */
    private String openId;

    /**
     * 微信 union_id
     */
    private String unionId;

    /**
     * 微信 昵称
     */
    private String wechatNickname;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 姓名
     */
    private String name;

    /**
     * 用户来源
     */
    private String sourceFrom;

    /**
     * 邀请人 uuid
     */
    private String inviterUuid;

    /**
     * 状态,1:正常,0:禁用, -1 被删除
     */
    private int status = 1;

}
