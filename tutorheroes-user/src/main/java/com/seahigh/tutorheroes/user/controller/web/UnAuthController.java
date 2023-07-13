package com.seahigh.tutorheroes.user.controller.web;

import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.user.VO.TutorEducationVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorPublicStatisticsVO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorVO;
import com.seahigh.tutorheroes.user.model.tutor.Tutor;
import com.seahigh.tutorheroes.user.model.user.User;
import com.seahigh.tutorheroes.user.service.tutor.TutorEducationService;
import com.seahigh.tutorheroes.user.service.tutor.TutorService;
import com.seahigh.tutorheroes.user.service.UserService;
import com.seahigh.tutorheroes.user.service.tutor.TutorStatisticsService;
import com.seahigh.tutorheroes.user.utils.TutorBeanUtils;
import com.seahigh.tutorheroes.user.utils.UserBeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/23
 * @description
 */
@RestController
@RequestMapping("/ua")
@Slf4j
public class UnAuthController {
    @Resource
    private TutorService tutorService;
    @Resource
    private UserService userService;
    @Resource
    private TutorEducationService tutorEducationService;
    @Resource
    private TutorStatisticsService tutorStatisticsService;
    @Resource
    private UserBeanUtil userBeanUtil;
    @Resource
    private TutorBeanUtils tutorBeanUtils;

    @GetMapping("/ping")
    public ServerResponseEntity<String> ping() {
        return ServerResponseEntity.success("user pong");
    }

    /*
     *  ============================= User ============================
     */
    // 获取 user 信息
    @GetMapping
    public ServerResponseEntity<UserPublicVO> getUserPublicInfoByUserId(@RequestParam Long userId) {
        User user = userService.getUserByUserId(userId);
        return ServerResponseEntity.success(userBeanUtil.mapModelToUserPublicVO(user));
    }

    @GetMapping("/public-infos")
    public ServerResponseEntity<List<UserPublicVO>> getUserPublicInfos(@RequestParam List<Long> userIds) {
        return ServerResponseEntity.success(userService.getUserPublicInfoList(userIds));
    }

    /*
     *  ============================= Tutor ============================
     */
    @GetMapping("/tutor/profile")
    public ServerResponseEntity<TutorVO> getTutorProfile(@RequestParam(required = false) Long tutorId) {
        Tutor tutor = tutorService.getTutor(tutorId);
        if (tutor == null) {
            throw new TutorHeroesException("tutor 不存在");
        }
        User user = userService.getUserByUserId(tutorId);
        TutorVO tutorVO = tutorBeanUtils.mapModelToTutorVO(tutor, user);

        log.info("请求 CourseCategory, 参数: tutorId: {}", tutorId);
        List<CourseCategoryVO> courseCategoryVOList = tutorService.getCourseCategory(tutorId);
        tutorVO.setAbilities(courseCategoryVOList);
        return ServerResponseEntity.success(tutorVO);
    }

    @GetMapping("/tutor/tutor-education-by-user")
    public ServerResponseEntity<List<TutorEducationVO>> getEducation(@RequestParam Long tutorId) {
        return tutorEducationService.getTutorEducation(tutorId, false);
    }

    @GetMapping("/tutor/tutor-highest-education")
    public ServerResponseEntity<TutorEducationVO> getHighestEducation(@RequestParam Long tutorId) {
        return tutorEducationService.getTutorHighestEducationByTutorId(tutorId);
    }

    @GetMapping("/tutor/statistics")
    public ServerResponseEntity<TutorPublicStatisticsVO> getTutorStatistics(@RequestParam Long tutorId) {
        return ServerResponseEntity.success(tutorStatisticsService.getTutorStatistics(tutorId));
    }
}
