package com.seahigh.tutorheroes.user.DTO.tutor;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description tutor可以新增和修改的信息
 */
@Data
public class TutorDTO {
    private String name;

    @NotNull(message = "biography 不能为空")
    private String biography;

    @NotNull(message = "nickname 不能为空")
    private String nickname;

    @NotNull(message = "avatar 不能为空")
    private String avatar;

    @NotNull(message = "gender 不能为空")
    private Integer gender;

    /**
     * CourseCategory 的 id
     */
    private List<Long> abilities;

    @NotNull(message = "languages 不能为空")
    private List<String> languages;
}
