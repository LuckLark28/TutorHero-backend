package com.seahigh.tutorheroes.user.VO.tutor;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TutorVO extends BaseVO {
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

    private List<TutorEducationVO> educationBackground;

    private Long rateCount;

    private Float averageRate;

    /**
     * 擅长的课程类别，本质是 CourseCategory 的 id
     */
    private List<CourseCategoryVO> abilities;
}
