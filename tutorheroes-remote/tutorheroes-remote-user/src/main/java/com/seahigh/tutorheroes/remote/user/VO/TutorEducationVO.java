package com.seahigh.tutorheroes.remote.user.VO;

import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import lombok.Data;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@Data
public class TutorEducationVO {
    /**
     * id
     */
    private String id;

    /**
     * user id
     */
    private String tutorId;

    private String universityId;


    private UniversityBasicInfoVO universityBasicInfo;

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
    private List<String> certificate;

    /**
     * 是否被验证通过 0 待审核，1 已认证，2 未通过
     */
    private Integer verified;

}
