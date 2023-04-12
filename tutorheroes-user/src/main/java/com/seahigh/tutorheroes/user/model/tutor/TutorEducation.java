package com.seahigh.tutorheroes.user.model.tutor;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TutorEducation extends BaseModel {
    // tutorId + universityId + degree 联合唯一约束, id 自增

    /**
     * user id
     */
    private Long tutorId;

    /**
     * 学校 uuid
     */
    private Long universityId;

    /**
     * 学历
     */
    private Integer degree;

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
     * 是否被验证通过 0 等待验证，1 验证通过，2 验证驳回
     */
    private Integer verified;
}
