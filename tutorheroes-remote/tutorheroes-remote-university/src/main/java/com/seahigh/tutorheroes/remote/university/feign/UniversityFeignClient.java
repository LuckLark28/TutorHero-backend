package com.seahigh.tutorheroes.remote.university.feign;

import com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

import static com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@FeignClient(value="tutorheroes-university", contextId = "university")
public interface UniversityFeignClient {
    @GetMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/university/basic-info")
    ServerResponseEntity<UniversityBasicInfoVO> getUniversityBasicInfo(@RequestParam("universityId")  Long id);

    @GetMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/university/list-basic-info-by-ids")
    ServerResponseEntity<List<UniversityBasicInfoVO>> getUniversityBasicInfoByIds(@RequestParam("universityIds") List<Long> ids);
}
