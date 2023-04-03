package com.seahigh.tutorheroes.remote.user.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.seahigh.tutorheroes.common.serializer.ImgJsonSerializer;
import com.seahigh.tutorheroes.common.vo.BaseVO;

/**
 * 用户表VO
 */
public class UserApiVO extends BaseVO {
    private static final long serialVersionUID = 1L;

    private String userUuid;

    private String nickName;

    /**
     * 头像的链接地址
     */
	@JsonSerialize(using = ImgJsonSerializer.class)
    private String avatar;

    private Integer status;

    public String getUserUuid() {
        return userUuid;
    }

    public void setUserUuid(String userUuid) {
        this.userUuid = userUuid;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "UserApiVO{" +
                "userUuid='" + userUuid + '\'' +
                ", nickName='" + nickName + '\'' +
                ", avatar='" + avatar + '\'' +
                ", status=" + status +
                '}';
    }
}
