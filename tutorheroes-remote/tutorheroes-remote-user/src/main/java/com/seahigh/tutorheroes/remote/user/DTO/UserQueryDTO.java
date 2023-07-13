package com.seahigh.tutorheroes.remote.user.DTO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/5/20
 * @description
 */
@Data
public class UserQueryDTO {

    /**
     * 创建时间(开始)
     */
    private Long timeCreatedFrom;

    /**
     * 创建时间(结束)
     */
    private Long timeCreateTo;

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
     * 是否是 tutor
     */
    private Integer isTutor;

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
    private Integer status;

}