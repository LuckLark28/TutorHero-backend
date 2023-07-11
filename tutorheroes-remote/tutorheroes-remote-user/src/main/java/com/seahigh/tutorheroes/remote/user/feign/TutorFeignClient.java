package com.seahigh.tutorheroes.remote.user.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import com.seahigh.tutorheroes.remote.user.VO.TutorEducationVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

import static com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX;

/**
 * @author wangyonggang
 * @date 2023/4/18
 * @description 用户信息feign连接
 */
@FeignClient(value = "tutorheroes-user",contextId = "tutor")
public interface TutorFeignClient {

    @GetMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/tutor/basic-info")
    ServerResponseEntity<TutorBasicInfoVO> getTutorBasicInfo(@RequestParam("tutorId") Long tutorId);

    @GetMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/tutor/basic-info-list-by-ids")
    ServerResponseEntity<List<TutorBasicInfoVO>> getTutorBasicInfosById(@RequestParam("tutorIds") List<Long> tutorIds);

    @GetMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/tutor/abilities")
    ServerResponseEntity<List<Long>> getTutorAbilities(@RequestParam("tutorId") Long tutorId);

    @GetMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/tutor/educations")
    ServerResponseEntity<List<TutorEducationVO>> getTutorEducations(@RequestParam("tutorId") Long tutorId);

}
