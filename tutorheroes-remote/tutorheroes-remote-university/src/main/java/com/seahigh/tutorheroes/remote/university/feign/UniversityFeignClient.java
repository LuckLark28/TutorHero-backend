package com.seahigh.tutorheroes.remote.university.feign;

import com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@FeignClient(value="tutorheroes-university", contextId = "university")
public interface UniversityFeignClient {
    @GetMapping(value = "/university/basic-info")
    ServerResponseEntity<UniversityBasicInfoVO> getUniversityBasicInfo(@RequestParam("universityId")  Long id);

    @GetMapping(value = "/university/list-basic-info-by-ids")
    ServerResponseEntity<List<UniversityBasicInfoVO>> getUniversityBasicInfoByIds(@RequestParam("universityIds") List<Long> ids);

    @GetMapping(value="/university/course-category/by-ids")
    ServerResponseEntity<List<CourseCategoryVO>> getCourseCategoriesByIds(@RequestParam("ids") List<Long> ids);

    @GetMapping(value="/university/course-category/chinese-names")
    ServerResponseEntity<List<String>> getCourseCategoryChineseNamesByIds(@RequestParam("ids") List<Long> ids);

    @GetMapping(value="/university/course-category/by-id")
    ServerResponseEntity<CourseCategoryVO> getCourseCategoryById(@RequestParam("id") Long id);

    @GetMapping("/university/course-category/children")
    ServerResponseEntity<List<CourseCategoryVO>> getCourseCategoriesByParentId(@RequestParam("parentId") Long parentId);
}
