package com.seahigh.tutorheroes.user.model;

import com.seahigh.tutorheroes.common.model.BaseModel;

public class User extends BaseModel {
    /**
     * userUuid
     */
    private String userUuid;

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
    private String wechatNickName;

    /**
     * 微信头像
     */
    private String wechatAvatar;

    /**
     * 用户名
     */
    private String username;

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
    private Long sourceFrom;

    /**
     * 是不是 tutor
     */
    private Boolean isTutor;

    /**
     * 状态,0:正常,1:禁用
     */
    private int status;

    public String getUserUuid() {
        return userUuid;
    }

    public void setUserUuid(String userUuid) {
        this.userUuid = userUuid;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getOpenId() {
        return openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }

    public String getUnionId() {
        return unionId;
    }

    public void setUnionId(String unionId) {
        this.unionId = unionId;
    }

    public String getWechatNickName() {
        return wechatNickName;
    }

    public void setWechatNickName(String wechatNickName) {
        this.wechatNickName = wechatNickName;
    }

    public String getWechatAvatar() {
        return wechatAvatar;
    }

    public void setWechatAvatar(String wechatAvatar) {
        this.wechatAvatar = wechatAvatar;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }

    public Long getSourceFrom() {
        return sourceFrom;
    }

    public void setSourceFrom(Long sourceFrom) {
        this.sourceFrom = sourceFrom;
    }
    public Boolean getTutor() {
        return isTutor;
    }

    public void setTutor(Boolean tutor) {
        isTutor = tutor;
    }


    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "User{" +
                "userUuid='" + userUuid + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", openId='" + openId + '\'' +
                ", unionId='" + unionId + '\'' +
                ", wechatNickName='" + wechatNickName + '\'' +
                ", wechatAvatar='" + wechatAvatar + '\'' +
                ", username='" + username + '\'' +
                ", avatar='" + avatar + '\'' +
                ", name='" + name + '\'' +
                ", inviteCode='" + inviteCode + '\'' +
                ", sourceFrom=" + sourceFrom +
                ", isTutor=" + isTutor +
                ", status=" + status +
                '}';
    }
}