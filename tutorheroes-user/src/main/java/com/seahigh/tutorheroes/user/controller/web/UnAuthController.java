package com.seahigh.tutorheroes.user.controller.web;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorEducationVO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorPublicStatisticsVO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorVO;
import com.seahigh.tutorheroes.user.model.user.User;
import com.seahigh.tutorheroes.user.service.tutor.TutorEducationService;
import com.seahigh.tutorheroes.user.service.tutor.TutorService;
import com.seahigh.tutorheroes.user.service.UserService;
import com.seahigh.tutorheroes.user.service.tutor.TutorStatisticsService;
import com.seahigh.tutorheroes.user.utils.UserBeanUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/23
 * @description
 */
@RestController
@RequestMapping("/ua")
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
        return userService.getUserPublicInfoList(userIds);
    }

    /*
     *  ============================= Tutor ============================
     */
    @GetMapping("/tutor/profile")
    public ServerResponseEntity<TutorVO> getTutorProfile(@RequestParam(required = false) Long tutorId) {
        return tutorService.getTutorProfile(tutorId);
    }

    @GetMapping("/tutor/tutor-education-by-user")
    public ServerResponseEntity<List<TutorEducationVO>> getEducation(@RequestParam Long tutorId) {
        return tutorEducationService.getTutorEducation(tutorId);
    }

    @GetMapping("/tutor/tutor-highest-education")
    public ServerResponseEntity<TutorEducationVO> getHighestEducation(@RequestParam Long tutorId) {
        return tutorEducationService.getTutorHighestEducationByTutorId(tutorId);
    }

    @GetMapping("/tutor/abilities")
    public ServerResponseEntity<List<CourseCategoryVO>> getTutorAbilities(@RequestParam Long tutorId) {
        return tutorService.getCourseCategory(tutorId);
    }

    @GetMapping("/tutor/statistics")
    public ServerResponseEntity<TutorPublicStatisticsVO> getTutorStatistics(@RequestParam Long tutorId) {
        return tutorStatisticsService.getTutorStatistics(tutorId);
    }
}
