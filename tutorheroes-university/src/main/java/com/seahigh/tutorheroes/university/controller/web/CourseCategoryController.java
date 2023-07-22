package com.seahigh.tutorheroes.university.controller.web;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.university.service.CourseCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/12
 * @description
 */
@RestController
@Slf4j
@RequestMapping("/ua/course-category")
public class CourseCategoryController {

    @Resource
    CourseCategoryService courseCategoryService;

    @GetMapping("/tree")
    public ServerResponseEntity<List<CourseCategoryVO>> getAllCourseCategoriesInTree() {
        return ServerResponseEntity.success(courseCategoryService.getAllCourseCategoriesInTree());
    }

    @GetMapping("/by-id")
    public ServerResponseEntity<CourseCategoryVO> getCourseCategoryById(@RequestParam Long id) {
        return ServerResponseEntity.success(courseCategoryService.getCourseCategoryById(id));
    }

    @GetMapping(value="/by-level")
    ServerResponseEntity<List<CourseCategoryVO>> getCourseCategoriesByLevel(@RequestParam Integer level){
        return ServerResponseEntity.success(courseCategoryService.getCourseCategoriesByLevel(level));
    }
}
