package com.seahigh.tutorheroes.user.service.tutor;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.remote.university.feign.CourseCategoryFeignClient;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import com.seahigh.tutorheroes.remote.user.VO.TutorEducationVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorDTO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorVO;
import com.seahigh.tutorheroes.user.access.tutor.*;
import com.seahigh.tutorheroes.user.access.user.UserAccess;
import com.seahigh.tutorheroes.user.model.tutor.Tutor;
import com.seahigh.tutorheroes.user.model.tutor.TutorAbilityMap;
import com.seahigh.tutorheroes.user.model.tutor.TutorEducation;
import com.seahigh.tutorheroes.user.model.user.TutorInvitationLog;
import com.seahigh.tutorheroes.user.model.user.User;
import com.seahigh.tutorheroes.user.utils.TutorBeanUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@Service
@Slf4j
public class TutorService {
    @Resource
    private TutorAccess tutorAccess;
    @Resource
    private TutorEducationAccess tutorEducationAccess;
    @Resource
    private UserAccess userAccess;
    @Resource
    private TutorAbilityMapAccess tutorAbilityMapAccess;
    @Resource
    private CourseCategoryFeignClient courseCategoryFeignClient;
    @Resource
    private TutorBeanUtils tutorBeanUtils;
    @Resource
    private TutorStatisticsAccess tutorStatisticsAccess;
    @Resource
    private TutorInvitationLogAccess tutorInvitationLogAccess;
    @Resource
    private UniversityFeignClient universityFeignClient;

    /**
     * 成为导师第一步，完善个人的 profile
     *
     * @param tutorDTO, 传参没有 name, name 会在第二步中拿到
     */
    @Transactional
    public ServerResponseEntity<String> saveProfile(TutorDTO tutorDTO) {
        Tutor tutor = new Tutor();
        tutor.setBiography(tutorDTO.getBiography());
        tutor.setLanguages(String.join(",", tutorDTO.getLanguages()));
        tutor.setId(AuthUserContext.get().getId());

        if (tutorAccess.retrieveTutorById(tutor.getId()) == null) {
            tutorAccess.insertTutor(tutor);
        } else {
            tutorAccess.updateTutorById(tutor);
        }

        User user = BeanUtil.copyProperties(tutorDTO, User.class);
        user.setId(AuthUserContext.get().getId());
        userAccess.updateUserById(user);

        return ServerResponseEntity.success("OK");
    }

    /**
     * 成为导师第二步，完善个人的学历背景
     */
    @Transactional
    public ServerResponseEntity<String> saveTutorNameAndAbilities(TutorDTO tutorDTO) {
        Long tutorId = AuthUserContext.get().getId();
        Tutor tutor = new Tutor();
        tutor.setId(tutorId);
        tutor.setName(tutorDTO.getName());
        tutorAccess.updateTutorById(tutor);

        // tutor 的擅长的课程类别的处理
        // TODO 这里有一个bug，如果用户修改了自己的能力，那么之前发布的商品应该下架
        List<TutorAbilityMap> tutorAbilityMaps = tutorAbilityMapAccess.retrieveTutorAbilityMapByTutorId(tutorId);
        List<Long> tutorAbilityMapIds = tutorAbilityMaps.stream().map(TutorAbilityMap::getId).collect(Collectors.toList());
        List<Long> toDeleteTutorAbilityMapIds = tutorAbilityMapIds.stream().filter(e -> !tutorDTO.getAbilities().contains(e)).collect(Collectors.toList());
        List<Long> toAddTutorAbilityMapIds = tutorDTO.getAbilities().stream().filter(e -> !tutorAbilityMapIds.contains(e)).collect(Collectors.toList());
        if (toDeleteTutorAbilityMapIds.size() > 0) {
            tutorAbilityMapAccess.deleteTutorAbilityMapByIds(toDeleteTutorAbilityMapIds);
        }
        if (toAddTutorAbilityMapIds.size() > 0) {
            tutorAbilityMapAccess.insertAbilityById(tutorId, toAddTutorAbilityMapIds);
        }

        return ServerResponseEntity.success("OK");
    }

    /**
     * 成为 导师 第三步，完成tutor的注册
     */
    @Transactional
    public ServerResponseEntity<String> becomeTutorFinish() {
        Long userId = AuthUserContext.get().getId();
        User user = userAccess.retrieveUserById(userId);
        if (user.getIsTutor()) {
            return ServerResponseEntity.success("OK");
        }
        Tutor tutor = tutorAccess.retrieveTutorById(userId);

        if (StrUtil.isBlank(user.getNickname()) || StrUtil.isBlank(tutor.getBiography()) || StrUtil.isBlank(tutor.getName()) || StrUtil.isBlank(tutor.getLanguages())) {
            return ServerResponseEntity.showFailMsg("请先完善个人信息");
        }

        List<TutorEducation> tutorEducations = tutorEducationAccess.retrieveTutorEducationByUserId(userId);
        if (tutorEducations.size() == 0) {
            return ServerResponseEntity.showFailMsg("请先完善个人学历信息");
        }

        List<TutorAbilityMap> tutorAbilityMaps = tutorAbilityMapAccess.retrieveTutorAbilityMapByTutorId(userId);
        if (tutorAbilityMaps.size() == 0) {
            return ServerResponseEntity.showFailMsg("请先完善个人擅长信息");
        }

        user.setIsTutor(true);
        userAccess.updateUserById(user);
        // 新建 tutor 的统计信息
        tutorStatisticsAccess.createNew(userId);
        return ServerResponseEntity.success("注册成功");
    }

    /**
     * 获取导师的个人信息
     * @param tutorId 导师的id
     * @return 导师的个人信息
     */
    public ServerResponseEntity<TutorVO> getTutorProfile(Long tutorId) {
        Tutor tutor = tutorAccess.retrieveTutorById(tutorId);
        if (tutor == null) {
            return ServerResponseEntity.showFailMsg("导师不存在");
        }
        User user = userAccess.retrieveUserById(tutorId);
        TutorVO tutorVO = tutorBeanUtils.mapModelToTutorVO(tutor, user);

        log.info("请求 CourseCategory, 参数: tutorId: {}", tutorId);
        ServerResponseEntity<List<CourseCategoryVO>> courseCategoryByTutorId = getCourseCategory(tutorId);
        tutorVO.setAbilities(courseCategoryByTutorId.getData());

        return ServerResponseEntity.success(tutorVO);
    }

    /**
     * 拿到导师的擅长的专业类别
     * @param tutorId: 导师的id
     */
    public ServerResponseEntity<List<CourseCategoryVO>> getCourseCategory(Long tutorId) {
        List<TutorAbilityMap> tutorAbilityMaps = tutorAbilityMapAccess.retrieveTutorAbilityMapByTutorId(tutorId);
        if (tutorAbilityMaps.size() == 0) {
            return ServerResponseEntity.success(Collections.emptyList());
        }
        List<Long> abilityIds = tutorAbilityMaps.stream().map(TutorAbilityMap::getCourseCategoryId).collect(Collectors.toList());
        List<CourseCategoryVO> courseCategories = courseCategoryFeignClient.getCourseCategoriesByIds(abilityIds);
        return ServerResponseEntity.success(courseCategories);
    }

    /**
     * 拿到 tutor 的真实姓名
     * @param tutorId tutor 的 id
     * @return tutor 的真实姓名
     */
    public ServerResponseEntity<String> getTutorName(Long tutorId) {
        log.info("TutorService # getTutorName tutorId: {}", tutorId);
        Tutor tutor = tutorAccess.retrieveTutorById(tutorId);
        if (tutor != null) {
            return ServerResponseEntity.success(tutor.getName());
        }
        return ServerResponseEntity.showFailMsg("tutor 不存在");
    }

    /**
     * 拿到 tutor 的基本信息
     * @param tutorId tutor 的 id
     * @return tutor 的基本信息
     */
    public TutorBasicInfoVO getTutorBasicInfo(Long tutorId) {
        Tutor tutor = tutorAccess.retrieveTutorById(tutorId);
        User user = userAccess.retrieveUserById(tutorId);
        return tutorBeanUtils.mapModelToTutorBasicInfoVO(user, tutor);
    }

    /**
     * 拿到 tutor 的基本信息
     * @param tutorIds tutor 的 id
     * @return tutor 的基本信息
     */
    public List<TutorBasicInfoVO> getTutorBasicInfos(List<Long> tutorIds) {
        if (tutorIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Tutor> tutors = tutorAccess.retrieveTutorsByIds(tutorIds);
        List<User> users = userAccess.retrieveUsersByIds(tutorIds);
        Map<Long, User> userIdMap = users.stream().collect(Collectors.toMap(User::getId, e -> e));

        // 获得对应的最高学历

        List<TutorEducation> tutorEducations = tutorEducationAccess.retrieveTutorEducations(tutorIds);
        Map<Long, List<TutorEducation>> idTutorEducationMap = tutorEducations.stream().collect(Collectors.groupingBy(TutorEducation::getTutorId));

        List<Long> universityIds = tutorEducations.stream().map(TutorEducation::getUniversityId).collect(Collectors.toList());
        List<UniversityBasicInfoVO> universityBasicInfoByIds = universityFeignClient.getUniversityBasicInfoByIds(universityIds);
        Map<Long, UniversityBasicInfoVO> idUniversityBasicInfoMap = universityBasicInfoByIds.stream().collect(Collectors.toMap(UniversityBasicInfoVO::getId, e -> e));


        List<TutorBasicInfoVO> tutorBasicInfoVOs = new ArrayList<>();
        for (Tutor tutor : tutors) {
            User user = userIdMap.get(tutor.getId());
            TutorBasicInfoVO tutorBasicInfoVO = tutorBeanUtils.mapModelToTutorBasicInfoVO(user, tutor);

            List<TutorEducation> collect = idTutorEducationMap.get(tutor.getId()).stream().filter(e -> e.getVerified() == 1).collect(Collectors.toList());
            TutorEducation tutorEducation;
            if (collect.size() == 0) {
                Optional<TutorEducation> max = tutorEducations.stream().max(Comparator.comparing(TutorEducation::getDegree));
                if (max.isPresent()) {
                    // 如果没有已认证的学历，则返回最高学历
                    tutorEducation = max.get();
                } else {
                    // TODO 报警
                    throw new RuntimeException("Tutor状态异常！");
                }
            } else {
                // 如果有已认证的学历，返回已认证的学历中最高的学历
                tutorEducation = collect.stream().max(Comparator.comparing(TutorEducation::getDegree)).get();
            }
            TutorEducationVO tutorEducationVO = tutorBeanUtils.mapModelToTutorEducationVO(tutorEducation, idUniversityBasicInfoMap.get(tutorEducation.getUniversityId()));
            tutorEducationVO.setCertificate(null);
            tutorBasicInfoVO.setHighestEducation(tutorEducationVO);

            tutorBasicInfoVOs.add(tutorBasicInfoVO);
        }
        return tutorBasicInfoVOs;
    }

    public ServerResponseEntity<String> getInvited(String invitationCode) {
        long inviterId = Long.parseLong(invitationCode, 0, invitationCode.length(), 36);
        Long inviteeId = AuthUserContext.get().getId();

        if (inviterId == inviteeId) {
            return ServerResponseEntity.showFailMsg("不能邀请自己");
        }
        Tutor inviter = tutorAccess.retrieveTutorById(inviterId);
        log.info("TutorService # getInvited inviter: {}", inviter);
        if (inviter == null) {
            return ServerResponseEntity.showFailMsg("邀请码无效，对方不是 tutor");
        }

        TutorInvitationLog tutorInvitationLog = tutorInvitationLogAccess.retrieveById(inviteeId);
        if (tutorInvitationLog != null) {
            return ServerResponseEntity.showFailMsg("你已经被邀请过了，快去邀请别人吧～");
        }

        TutorInvitationLog userInvitationLog1 = tutorInvitationLogAccess.retrieveById(inviterId);
        if (userInvitationLog1 != null && Objects.equals(userInvitationLog1.getInviterId(), inviteeId)) {
            return ServerResponseEntity.showFailMsg("不能互相邀请，尝试邀请别的小伙伴吧～");
        }

        TutorInvitationLog tutorInvitationLogToSave = new TutorInvitationLog();
        tutorInvitationLogToSave.setId(inviteeId);
        tutorInvitationLogToSave.setInviterId(inviterId);
        tutorInvitationLogAccess.create(tutorInvitationLogToSave);

        return ServerResponseEntity.success("OK");
    }

    public List<Long> getTutorAbilities(Long tutorId) {
        return tutorAbilityMapAccess.retrieveTutorAbilityMapByTutorId(tutorId).stream().map(TutorAbilityMap::getCourseCategoryId).collect(Collectors.toList());
    }
}