package com.seahigh.tutorheroes.university.controller;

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
@RequestMapping("/university/course-category")
public class CourseCategoryController {

    @Resource
    CourseCategoryService courseCategoryService;

    @GetMapping("/tree")
    public ServerResponseEntity<List<CourseCategoryVO>> getAllCourseCategoriesInTree() {
        return courseCategoryService.getAllCourseCategoriesInTree();
    }

    @GetMapping("/children")
    public ServerResponseEntity<List<CourseCategoryVO>> getCourseCategoriesByParentId(@RequestParam Long parentId) {
        return courseCategoryService.getCourseCategoriesByParentId(parentId);
    }

    @GetMapping("/by-ids")
    public ServerResponseEntity<List<CourseCategoryVO>> getCourseCategoriesByIds(@RequestParam List<Long> ids) {
        return courseCategoryService.getCourseCategoriesByIds(ids);
    }

    @GetMapping("/by-id")
    public ServerResponseEntity<CourseCategoryVO> getCourseCategoryById(@RequestParam Long id) {
        return courseCategoryService.getCourseCategoryById(id);
    }

    @GetMapping(value="/chinese-names")
    ServerResponseEntity<List<String>> getCourseCategoryChineseNamesByIds(@RequestParam List<Long> ids){
        return courseCategoryService.getCourseCategoryChineseNamesByIds(ids);
    }

    @GetMapping(value="/by-level")
    ServerResponseEntity<List<CourseCategoryVO>> getCourseCategoriesByLevel(@RequestParam Integer level){
        return courseCategoryService.getCourseCategoriesByLevel(level);
    }



}
