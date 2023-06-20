package com.seahigh.tutorheroes.remote.user.VO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
@Data
public class TutorBasicInfoVO {
    private String id;

    /**
     * 这些字段 由 user 表提供
     */
    private String nickname;
    private String avatar;
    private String gender;

    private String level;

    private TutorEducationVO highestEducation;

//    private String country;

    private Long timeCreated;

}
