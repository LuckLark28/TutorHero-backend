package com.seahigh.tutorheroes.university.controller.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.feign.CourseCategoryFeignClient;
import com.seahigh.tutorheroes.university.service.CourseCategoryService;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/20
 * @description
 */
@RestController
public class CourseCategoryFeignController implements CourseCategoryFeignClient {

    @Resource
    private CourseCategoryService courseCategoryService;

    @Override
    public ServerResponseEntity<List<CourseCategoryVO>> getCourseCategoriesByIds(List<Long> ids) {
        return courseCategoryService.getCourseCategoriesByIds(ids);
    }

    @Override
    public ServerResponseEntity<List<String>> getCourseCategoryChineseNamesByIds(List<Long> ids) {
        return courseCategoryService.getCourseCategoryChineseNamesByIds(ids);
    }

    @Override
    public ServerResponseEntity<CourseCategoryVO> getCourseCategoryById(Long id) {
        return courseCategoryService.getCourseCategoryById(id);
    }

    @Override
    public ServerResponseEntity<List<CourseCategoryVO>> getCourseCategoriesByParentId(Long parentId) {
        return courseCategoryService.getCourseCategoriesByParentId(parentId);
    }
}
