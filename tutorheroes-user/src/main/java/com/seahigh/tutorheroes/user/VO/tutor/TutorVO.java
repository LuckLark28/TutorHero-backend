package com.seahigh.tutorheroes.user.VO.tutor;

import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.user.VO.UserEducationVO;
import lombok.Data;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@Data
public class TutorVO {
    private String id;

    /**
     * 这些字段 由 user 表提供
     */
    private String nickname;
    private String avatar;
    private String country;

    /**
     * 这些字段由 tutor 表提供
     */
    private String biography;
    private String[] languages;
    private String level;

    private List<UserEducationVO> educationBackground;

    private Long rateCount;

    private Float averageRate;

    /**
     * 擅长的课程类别，本质是 CourseCategory 的 id
     */
    private CourseCategoryVO[] abilities;
}
