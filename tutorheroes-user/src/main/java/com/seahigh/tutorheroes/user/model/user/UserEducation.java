package com.seahigh.tutorheroes.user.model.user;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class UserEducation extends BaseModel {
    // userUuid + universityUuid + degree 联合唯一约束, id 自增

    /**
     * user id
     */
    private Long userId;

    /**
     * 学校 uuid
     */
    private String universityUuid;

    /**
     * 学历
     */
    private String degree;

    /**
     * 专业
     */
    private String major;

    /**
     * 入学时间,精确到月
     */
    private String startTime;

    /**
     * 毕业时间,精确到月
     */
    private String endTime;

    /**
     * 学历证书的图片链接
     */
    private String certificate;

    /**
     * 是否被验证通过
     */
    private Boolean verified;

}
