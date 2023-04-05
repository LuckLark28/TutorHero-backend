package com.seahigh.tutorheroes.university.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;

public class UserEduBackground extends BaseModel {

    /**
     * 用户 uuid
     */
    private String userUuid;

    /**
     * 学校 id
     */
    private Long universityId;

    /**
     * 专业
     */
    private String major;

    /**
     * 学历
     */
    private String degree;

    /**
     * 入学时间
     */
    private Long startTime;

    /**
     * 毕业时间
     */
    private Long endTime;

    /**
     * 在读状态
     */
    private Integer status;

    /**
     * 是否认证
     */
    private Boolean isVerified;

}
