package com.seahigh.tutorheroes.user.controller.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import com.seahigh.tutorheroes.remote.user.feign.TutorFeignClient;
import com.seahigh.tutorheroes.user.service.tutor.TutorService;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/20
 * @description
 */

@RestController
public class TutorFeignController implements TutorFeignClient {
    @Resource
    private TutorService tutorService;

    @Override
    public ServerResponseEntity<TutorBasicInfoVO> getTutorBasicInfo(Long tutorId) {
        return tutorService.getTutorBasicInfo(tutorId);
    }

    @Override
    public ServerResponseEntity<List<TutorBasicInfoVO>> getTutorBasicInfosById(List<Long> tutorIds) {
        return tutorService.getTutorBasicInfosById(tutorIds);
    }
}
