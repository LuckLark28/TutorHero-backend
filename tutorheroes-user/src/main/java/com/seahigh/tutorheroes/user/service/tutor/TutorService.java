package com.seahigh.tutorheroes.user.service.tutor;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.remote.university.feign.CourseCategoryFeignClient;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorDTO;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorEducationDTO;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorQueryDTO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorEducationVO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorVO;
import com.seahigh.tutorheroes.user.access.tutor.TutorAbilityMapAccess;
import com.seahigh.tutorheroes.user.access.tutor.TutorAccess;
import com.seahigh.tutorheroes.user.access.tutor.TutorEducationAccess;
import com.seahigh.tutorheroes.user.access.tutor.TutorStatisticsAccess;
import com.seahigh.tutorheroes.user.access.user.UserAccess;
import com.seahigh.tutorheroes.user.constants.TutorDegreeEnum;
import com.seahigh.tutorheroes.user.constants.TutorEducationStatusEnum;
import com.seahigh.tutorheroes.user.constants.TutorLevelEnum;
import com.seahigh.tutorheroes.user.model.tutor.Tutor;
import com.seahigh.tutorheroes.user.model.tutor.TutorAbilityMap;
import com.seahigh.tutorheroes.user.model.tutor.TutorEducation;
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

    /**
     * 分页获取导师列表
     */
    public ServerResponseEntity<List<TutorVO>> getTutorsInPage(PageDTO pageDTO, TutorQueryDTO tutorQueryDTO) {
        Page<Tutor> tutorPage = tutorAccess.retrieveTutorPage(pageDTO, tutorQueryDTO);
        List<Tutor> tutors = tutorPage.getRecords();
        List<Long> tutorIds = tutors.stream().map(Tutor::getId).collect(Collectors.toList());

        List<User> users = userAccess.retrieveUsersByIds(tutorIds);

        HashMap<Long, User> userMap = new HashMap<>();
        users.forEach(e -> userMap.put(e.getId(), e));

        HashMap<Long, Tutor> tutorMap = new HashMap<>();
        tutors.forEach(e -> tutorMap.put(e.getId(), e));

        List<TutorVO> tutorVOS = new ArrayList<>();
        for (Long tutorId : tutorIds) {
            User user = userMap.get(tutorId);
            Tutor tutor = tutorMap.get(tutorId);

            TutorVO tutorVO = BeanUtil.copyProperties(tutor, TutorVO.class);

            tutorVO.setNickname(user.getNickname());
            tutorVO.setAvatar(user.getAvatar());
            tutorVO.setCountry(user.getCountry());


            tutorVO.setLanguages(tutor.getLanguages().split(","));
            tutorVO.setLevel(TutorLevelEnum.getLevelByValue(tutor.getLevel()));

            tutorVOS.add(tutorVO);
        }

        return ServerResponseEntity.success(tutorVOS);
    }

    /**
     * 成为导师第一步，完善个人的 profile
     *
     * @param tutorDTO, 传参没有 name, name 会在第二步中拿到
     */
    @Transactional
    public ServerResponseEntity<TutorVO> saveProfile(TutorDTO tutorDTO) {
        Tutor tutor = new Tutor();
        tutor.setBiography(tutorDTO.getBiography());
        tutor.setLanguages(String.join(",", tutorDTO.getLanguages()));
        tutor.setId(AuthUserContext.get().getId());
        tutor.setStatus(1);

        if (tutorAccess.retrieveTutorById(tutor.getId()) == null) {
            tutorAccess.insertTutor(tutor);
        } else {
            tutorAccess.updateTutorById(tutor);
        }

        User user = BeanUtil.copyProperties(tutorDTO, User.class);
        user.setId(AuthUserContext.get().getId());
        userAccess.updateUserById(user);

        return ServerResponseEntity.success(BeanUtil.copyProperties(tutor, TutorVO.class));
    }

    public ServerResponseEntity<TutorVO> getTutorProfile(Long tutorId) {
        Tutor tutor = tutorAccess.retrieveTutorById(tutorId);
        if (tutor == null) {
            return ServerResponseEntity.showFailMsg("导师不存在");
        }
        User user = userAccess.retrieveUserById(tutorId);
        TutorVO tutorVO = BeanUtil.copyProperties(tutor, TutorVO.class);
        tutorVO.setNickname(user.getNickname());
        tutorVO.setAvatar(user.getAvatar());

        log.info("请求 CourseCategory, 参数: tutorId: {}", tutorId);
        ServerResponseEntity<List<CourseCategoryVO>> courseCategoryByTutorId = getCourseCategoryByTutorId(tutorId);
        tutorVO.setAbilities(courseCategoryByTutorId.getData());

        log.info("获取 Tutor Education");
        List<TutorEducation> tutorEducations = tutorEducationAccess.retrieveTutorEducationByUserId(tutorId);

        if (tutorEducations.size() > 0) {
            List<TutorEducationVO> tutorEducationVOS = tutorBeanUtils._mapTutorEducationToVO(tutorEducations);
            tutorVO.setEducationBackground(tutorEducationVOS);
        }

        return ServerResponseEntity.success(tutorVO);
    }

    /**
     * 成为导师第二步，完善个人的学历背景
     */
    @Transactional
    public ServerResponseEntity<TutorVO> saveTutorNameAndAbilities(TutorDTO tutorDTO) {
        Long tutorId = AuthUserContext.get().getId();
        Tutor tutor = new Tutor();
        tutor.setId(tutorId);
        tutor.setName(tutorDTO.getName());
        tutorAccess.updateTutorById(tutor);

        // tutor 的擅长的课程类别的处理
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

        return ServerResponseEntity.success(BeanUtil.copyProperties(tutor, TutorVO.class));
    }

    /**
     * 成为 导师 第三步，完成tutor的注册
     */
    @Transactional
    public ServerResponseEntity<String> becomeTutorFinish() {
        Long userId = AuthUserContext.get().getId();
        User user = userAccess.retrieveUserById(userId);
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
     * 拿到导师的擅长的专业类别
     * @param tutorId
     * @return
     */
    public ServerResponseEntity<List<CourseCategoryVO>> getCourseCategoryByTutorId(Long tutorId) {
        List<TutorAbilityMap> tutorAbilityMaps = tutorAbilityMapAccess.retrieveTutorAbilityMapByTutorId(tutorId);
        if (tutorAbilityMaps.size() == 0) {
            return ServerResponseEntity.success(Collections.emptyList());
        }
        List<Long> abilityIds = tutorAbilityMaps.stream().map(TutorAbilityMap::getCourseCategoryId).collect(Collectors.toList());
        return courseCategoryFeignClient.getCourseCategoriesByIds(abilityIds);
    }

    public ServerResponseEntity<String> getTutorName(Long tutorId) {
        log.info("TutorService # getTutorName tutorId: {}", tutorId);
        Tutor tutor = tutorAccess.retrieveTutorById(tutorId);
        if (tutor != null) {
            return ServerResponseEntity.success(tutor.getName());
        }
        return ServerResponseEntity.showFailMsg("tutor 异常");
    }

    public ServerResponseEntity<TutorBasicInfoVO> getTutorBasicInfo(Long tutorId) {
        Tutor tutor = tutorAccess.retrieveTutorById(tutorId);
        User user = userAccess.retrieveUserById(tutorId);

        TutorBasicInfoVO tutorBasicInfoVO = _mapUserAndTutorToTutorBasicInfoVO(user, tutor);

        return ServerResponseEntity.success(tutorBasicInfoVO);
    }

    public ServerResponseEntity<List<TutorBasicInfoVO>> getTutorBasicInfosById(List<Long> tutorIds) {
        List<Tutor> tutors = tutorAccess.retrieveTutorsByIds(tutorIds);
        List<User> users = userAccess.retrieveUsersByIds(tutorIds);
        Map<Long, User> userIdMap = users.stream().collect(Collectors.toMap(User::getId, e -> e));

        List<TutorBasicInfoVO> tutorBasicInfoVOs = new ArrayList<>();
        for (Tutor tutor : tutors) {
            User user = userIdMap.get(tutor.getId());
            TutorBasicInfoVO tutorBasicInfoVO = _mapUserAndTutorToTutorBasicInfoVO(user, tutor);
            tutorBasicInfoVOs.add(tutorBasicInfoVO);
        }
        return ServerResponseEntity.success(tutorBasicInfoVOs);
    }

    private TutorBasicInfoVO _mapUserAndTutorToTutorBasicInfoVO(User user, Tutor tutor) {
        TutorBasicInfoVO tutorBasicInfoVO = BeanUtil.copyProperties(user, TutorBasicInfoVO.class);
        tutorBasicInfoVO.setLevel(tutor.getLevel());
        return tutorBasicInfoVO;
    }
}