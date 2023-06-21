package com.seahigh.tutorheroes.user.controller.feign;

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
    public TutorBasicInfoVO getTutorBasicInfo(Long tutorId) {
        return tutorService.getTutorBasicInfo(tutorId);
    }

    @Override
    public List<TutorBasicInfoVO> getTutorBasicInfosById(List<Long> tutorIds) {
        return tutorService.getTutorBasicInfos(tutorIds);
    }

    @Override
    public List<Long> getTutorAbilities(Long tutorId) {
        return tutorService.getTutorAbilities(tutorId);
    }
}
