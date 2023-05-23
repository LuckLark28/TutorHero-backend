package com.seahigh.tutorheroes.remote.university.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

import static com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX;

/**
 * @author wangyonggang
 * @date 2023/5/20
 * @description
 */
@FeignClient(value="tutorheroes-university", contextId = "course-category")
public interface CourseCategoryFeignClient {
    @GetMapping(value=FEIGN_INSIDE_URL_PREFIX + "/insider/university/course-category/by-ids")
    ServerResponseEntity<List<CourseCategoryVO>> getCourseCategoriesByIds(@RequestParam("ids") List<Long> ids);

    @GetMapping(value=FEIGN_INSIDE_URL_PREFIX + "/insider/university/course-category/chinese-names")
    ServerResponseEntity<List<String>> getCourseCategoryChineseNamesByIds(@RequestParam("ids") List<Long> ids);

    @GetMapping(value=FEIGN_INSIDE_URL_PREFIX + "/insider/university/course-category/by-id")
    ServerResponseEntity<CourseCategoryVO> getCourseCategoryById(@RequestParam("id") Long id);

    @GetMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/university/course-category/children")
    ServerResponseEntity<List<CourseCategoryVO>> getCourseCategoriesByParentId(@RequestParam("parentId") Long parentId);
}
