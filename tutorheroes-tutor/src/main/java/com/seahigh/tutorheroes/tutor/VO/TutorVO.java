package com.seahigh.tutorheroes.tutor.VO;

import com.seahigh.tutorheroes.remote.user.vo.UserEducationVO;
import lombok.Data;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
@Data
public class TutorVO {
    private String tutorUuid;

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
    private String languages;
    private String level;

    /**
     * 这些字段由 abilityCode 解析得到
     */
    private List<String> abilities;

    private List<UserEducationVO> educationBackground;

    private Long rateCount;

    private Float averageRate;

}
