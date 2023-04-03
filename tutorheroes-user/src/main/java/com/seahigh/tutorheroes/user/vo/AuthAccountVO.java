package com.seahigh.tutorheroes.user.vo;

public class AuthAccountVO {
    /**
     * 用户唯一id
     */
    private String userUuid;

    private String username;

    /**
     * 状态 1:启用 0:禁用
     */
    private Integer status;

    /**
     * 创建ip
     */
    private String createIp;


    public String getUserUuid() {
        return userUuid;
    }

    public void setUserUuid(String userUuid) {
        this.userUuid = userUuid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getCreateIp() {
        return createIp;
    }

    public void setCreateIp(String createIp) {
        this.createIp = createIp;
    }

    @Override
    public String toString() {
        return "AuthAccountVO{" +
                "userUuid='" + userUuid + '\'' +
                ", username='" + username + '\'' +
                ", status=" + status +
                ", createIp='" + createIp + '\'' +
                '}';
    }
}
