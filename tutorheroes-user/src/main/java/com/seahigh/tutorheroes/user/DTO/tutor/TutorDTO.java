package com.seahigh.tutorheroes.user.DTO.tutor;

import lombok.Data;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description tutor可以新增和修改的信息
 */
@Data
public class TutorDTO {
    private String name;

    private String biography;

    private String nickname;

    private String avatar;

    /**
     * CourseCategory 的 id
     */
    private List<Long> abilities;

    private String[] languages;
}
