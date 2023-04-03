package com.seahigh.tutorheroes.security.bo;

public class UserInfoInTokenBO {
    /**
     * 全局唯一 用户 uuid
     */
    private String userUuid;


    /**
     * 是否是 tutor
     */
    private boolean isTutor;

    /**
     * 系统类型
     * @see com.seahigh.tutorheroes.common.constants.SystemTypeEnum
     */
    private Integer sysType;

    public String getUserUuid() {
        return userUuid;
    }

    public void setUserUuid(String userUuid) {
        this.userUuid = userUuid;
    }

    public boolean isTutor() {
        return isTutor;
    }

    public void setTutor(boolean tutor) {
        isTutor = tutor;
    }

    public Integer getSysType() {
        return sysType;
    }

    public void setSysType(Integer sysType) {
        this.sysType = sysType;
    }

    @Override
    public String toString() {
        return "UserInfoInTokenBO{" +
                "userUuid='" + userUuid + '\'' +
                ", isTutor=" + isTutor +
                ", sysType=" + sysType +
                '}';
    }
}
