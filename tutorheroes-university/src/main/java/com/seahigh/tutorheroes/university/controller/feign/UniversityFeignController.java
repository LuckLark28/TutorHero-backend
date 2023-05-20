package com.seahigh.tutorheroes.university.controller.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import com.seahigh.tutorheroes.university.service.UniversityService;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/20
 * @description
 */
public class UniversityFeignController implements UniversityFeignClient {

    @Resource
    private UniversityService universityService;

    @Override
    public ServerResponseEntity<UniversityBasicInfoVO> getUniversityBasicInfo(Long id) {
        return null;
    }

    @Override
    public ServerResponseEntity<List<UniversityBasicInfoVO>> getUniversityBasicInfoByIds(List<Long> ids) {
        return universityService.getUniversityBasicInfoByIds(ids);
    }
}
