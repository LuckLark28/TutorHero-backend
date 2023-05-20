package com.seahigh.tutorheroes.university.controller.backstage;

import com.seahigh.tutorheroes.university.service.CourseCategoryService;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/5/20
 * @description
 */
@RestController("BackstageCourseCategoryController")
public class CourseCategoryController {
    @Resource
    private CourseCategoryService courseCategoryService;

    // TODO 增删改的逻辑
}
