package com.seahigh.tutorheroes.remote.university.VO;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/12
 * @description
 */
@Data
public class CourseCategoryVO {
    private Long id;

    private String chineseName;

    private String englishName;

    private String description;

    private Integer level;

    private Long parentId;

    private List<CourseCategoryVO> children = new ArrayList<>();

    private CourseCategoryVO parent;
}
