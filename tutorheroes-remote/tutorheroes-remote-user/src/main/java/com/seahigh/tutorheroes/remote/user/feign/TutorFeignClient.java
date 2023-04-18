package com.seahigh.tutorheroes.remote.user.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author wangyonggang
 * @date 2023/4/18
 * @description 用户信息feign连接
 */
@FeignClient(value = "tutorheroes-user",contextId = "tutor")
public interface TutorFeignClient {

    @GetMapping("/tutor/basic-info")
    ServerResponseEntity<TutorBasicInfoVO> getTutorBasicInfo(@RequestParam("tutorId") Long tutorId);
}
