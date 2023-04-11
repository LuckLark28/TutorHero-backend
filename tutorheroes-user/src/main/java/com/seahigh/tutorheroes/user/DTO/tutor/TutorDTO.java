package com.seahigh.tutorheroes.user.DTO.tutor;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description 用户可以新增和修改的信息
 */
@Data
public class TutorDTO {
    private String name;

    private String biography;

    private String[] abilities;

    private String[] languages;
}
