package com.seahigh.tutorheroes.user.controller.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import com.seahigh.tutorheroes.remote.user.VO.TutorEducationVO;
import com.seahigh.tutorheroes.remote.user.feign.TutorFeignClient;
import com.seahigh.tutorheroes.user.model.tutor.Tutor;
import com.seahigh.tutorheroes.user.model.user.User;
import com.seahigh.tutorheroes.user.service.UserService;
import com.seahigh.tutorheroes.user.service.tutor.TutorEducationService;
import com.seahigh.tutorheroes.user.service.tutor.TutorService;
import com.seahigh.tutorheroes.user.utils.TutorBeanUtils;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/5/20
 * @description
 */

@RestController
public class TutorFeignController implements TutorFeignClient {
    @Resource
    private TutorService tutorService;
    @Resource
    private UserService userService;
    @Resource
    private TutorBeanUtils tutorBeanUtils;
    @Resource
    private TutorEducationService tutorEducationService;

    @Override
    public ServerResponseEntity<TutorBasicInfoVO> getTutorBasicInfo(Long tutorId) {
        Tutor tutor = tutorService.getTutor(tutorId);
        User user = userService.getUserByUserId(tutorId);
        return ServerResponseEntity.success(tutorBeanUtils.mapModelToTutorBasicInfoVO(user, tutor));
    }

    @Override
    public ServerResponseEntity<List<TutorBasicInfoVO>> getTutorBasicInfosById(List<Long> tutorIds) {
        if (tutorIds.size() == 0) {
            return ServerResponseEntity.success(Collections.emptyList());
        }

        List<Tutor> tutors = tutorService.getTutors(tutorIds);
        List<User> users = userService.getUserListByIds(tutorIds);
        Map<Long, User> idUserMap = users.stream().collect(Collectors.toMap(User::getId, Function.identity()));

        Map<Long, TutorEducationVO> tutorHighestEducations = tutorEducationService.getTutorHighestEducations(tutorIds);

        List<TutorBasicInfoVO> res = new ArrayList<>();
        for (Tutor tutor : tutors) {
            User user = idUserMap.get(tutor.getId());
            TutorBasicInfoVO tutorBasicInfoVO = tutorBeanUtils.mapModelToTutorBasicInfoVO(user, tutor);
            tutorBasicInfoVO.setHighestEducation(tutorHighestEducations.get(tutor.getId()));
            res.add(tutorBasicInfoVO);
        }

        return ServerResponseEntity.success(res);
    }

    @Override
    public ServerResponseEntity<List<Long>> getTutorAbilities(Long tutorId) {
        return ServerResponseEntity.success(tutorService.getTutorAbilityIds(tutorId));
    }

    @Override
    public ServerResponseEntity<List<TutorEducationVO>> getTutorEducations(Long tutorId) {
        return tutorEducationService.getTutorEducation(tutorId, false);
    }
}
