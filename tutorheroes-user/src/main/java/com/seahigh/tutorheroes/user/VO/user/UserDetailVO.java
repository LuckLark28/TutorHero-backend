package com.seahigh.tutorheroes.user.VO.user;

import com.seahigh.tutorheroes.remote.user.vo.UserEducationVO;
import lombok.Data;

@Data
public class UserDetailVO {
    /**
     * 创建时间戳
     */
    private Long timeCreated;

    /**
     * 更新时间戳
     */
    private Long timeUpdated;

    /**
     * 删除时间戳
     */
    private Long timeDeleted;

    /**
     * user id
     */
    private Long id;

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
     * 微信头像
     */
    private String wechatAvatar;

    /**
     * 昵称
     */
    private String nickname;


    /**
     * 头像
     */
    private String avatar;

    /**
     * 姓名
     */
    private String name;

    /**
     * 邀请码
     */
    private String inviteCode;

    /**
     * 用户来源
     */
    private String sourceFrom;

    /**
     * 邀请人 uuid
     */
    private String inviterUuid;

    /**
     * 是不是 tutor
     */
    private Boolean isTutor;

    /**
     * 状态,1:正常,0:禁用
     */
    private int status = 1;

    /**
     * 用户的教育背景
     */
    private UserEducationVO[] educationBackground;
}
