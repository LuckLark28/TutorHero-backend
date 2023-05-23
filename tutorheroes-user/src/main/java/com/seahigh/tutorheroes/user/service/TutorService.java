package com.seahigh.tutorheroes.user.service;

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
import com.seahigh.tutorheroes.user.access.TutorAbilityMapAccess;
import com.seahigh.tutorheroes.user.access.TutorAccess;
import com.seahigh.tutorheroes.user.access.TutorEducationAccess;
import com.seahigh.tutorheroes.user.access.UserAccess;
import com.seahigh.tutorheroes.user.constants.TutorDegreeEnum;
import com.seahigh.tutorheroes.user.constants.TutorEducationStatusEnum;
import com.seahigh.tutorheroes.user.constants.TutorLevelEnum;
import com.seahigh.tutorheroes.user.model.tutor.Tutor;
import com.seahigh.tutorheroes.user.model.tutor.TutorAbilityMap;
import com.seahigh.tutorheroes.user.model.tutor.TutorEducation;
import com.seahigh.tutorheroes.user.model.user.User;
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
    private UniversityFeignClient universityFeignClient;

    @Resource
    private CourseCategoryFeignClient courseCategoryFeignClient;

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
        List<Long> universityIds = tutorEducations.stream().map(TutorEducation::getUniversityId).collect(Collectors.toList());
        log.info("获取 Tutor Education 的 university, 参数: universityIds: {}", universityIds);
        ServerResponseEntity<List<UniversityBasicInfoVO>> universityBasicInfoByIds = universityFeignClient.getUniversityBasicInfoByIds(universityIds);
        List<UniversityBasicInfoVO> universityBasicInfoVOS = universityBasicInfoByIds.getData();

        Map<Long, UniversityBasicInfoVO> universityBasicInfoVOMap = universityBasicInfoVOS.stream().collect(Collectors.toMap(UniversityBasicInfoVO::getId, e->e));
        List<TutorEducationVO> tutorEducationVOS = new ArrayList<>();
        tutorEducations.forEach(e -> {
            TutorEducationVO tutorEducationVO = BeanUtil.copyProperties(e, TutorEducationVO.class);
            tutorEducationVO.setUniversityBasicInfo(universityBasicInfoVOMap.get(e.getUniversityId()));
            tutorEducationVOS.add(tutorEducationVO);
        });

        tutorVO.setEducationBackground(tutorEducationVOS);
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
     * @return
     */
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
        log.info(user.toString());
        userAccess.updateUserById(user);
        return ServerResponseEntity.success("注册成功");
    }

    /* START ================================= 以下是导师的学历背景的修改 ================================= */

    public ServerResponseEntity<TutorEducationVO> saveTutorEducation(TutorEducationDTO tutorEducationDTO) {
        log.info("保存导师的学历背景, 参数: tutorEducationDTO: {}", tutorEducationDTO);
        if (tutorEducationDTO.getTutorId() != null && !(Objects.equals(AuthUserContext.get().getSysType(), SystemTypeEnum.PLATFORM.value()))) {
            log.warn("非法参数，传入了 tutorId ，但不是管理后台操作");
            return ServerResponseEntity.showFailMsg("非法操作");
        } else if (tutorEducationDTO.getTutorId() == null) {
            tutorEducationDTO.setTutorId(AuthUserContext.get().getId());
        }

        TutorEducation tmpTutorEducation = BeanUtil.copyProperties(tutorEducationDTO, TutorEducation.class);
        tmpTutorEducation.setCertificate(String.join(",", tutorEducationDTO.getCertificate()));

        // 查看有没有重复的学历
        List<TutorEducation> tutorEducations = tutorEducationAccess.retrieveTutorEducationByUniversityAndDegree(tutorEducationDTO.getTutorId(), tutorEducationDTO.getUniversityId(), tutorEducationDTO.getDegree());
        if (tutorEducations.size() > 0) {
            String failMessage = StrUtil.format("已经存在{}-{}的学历", tutorEducationDTO.getMajor(), TutorDegreeEnum.getNameByValue(tutorEducationDTO.getDegree()));
            log.info(failMessage);
            return ServerResponseEntity.showFailMsg(failMessage);
        }

        TutorEducation tutorEducation = tutorEducationAccess.insert(tmpTutorEducation);
        TutorEducationVO tutorEducationVO = BeanUtil.copyProperties(tutorEducation, TutorEducationVO.class);
        // 请求 university 数据
        log.info("请求 university 数据, universityId: {}", tutorEducation.getUniversityId());
        ServerResponseEntity<UniversityBasicInfoVO> universityBasicInfo = universityFeignClient.getUniversityBasicInfo(tutorEducation.getUniversityId());
        log.info("获得 university 返回: {}", universityBasicInfo.toString());
        if (universityBasicInfo.isSuccess()) {
            tutorEducationVO.setUniversityBasicInfo(universityBasicInfo.getData());
        }

        return ServerResponseEntity.success(tutorEducationVO);

    }

    public ServerResponseEntity<String> deleteTutorEducation(Long tutorEducationId) {
        TutorEducation tutorEducation = tutorEducationAccess.retrieveTutorEducation(tutorEducationId);
        if (!Objects.equals(tutorEducation.getTutorId(), AuthUserContext.get().getId()) && !(Objects.equals(AuthUserContext.get().getSysType(), SystemTypeEnum.PLATFORM.value()))) {
            return ServerResponseEntity.showFailMsg("非法操作");
        }
        tutorEducationAccess.deleteTutorEducationById(tutorEducationId);
        return ServerResponseEntity.success("删除成功");
    }

    public ServerResponseEntity<List<TutorEducationVO>> getTutorEducationByTutorId(Long tutorId) {
        List<TutorEducation> tutorEducations = tutorEducationAccess.retrieveTutorEducationByUserId(tutorId);
        if (tutorEducations.size() == 0) {
            return ServerResponseEntity.success(Collections.emptyList());
        }
        List<Long> universityIds = tutorEducations.stream().map(TutorEducation::getUniversityId).collect(Collectors.toList());

        // 请求 university 数据, 如果没有数据, let it crash
        ServerResponseEntity<List<UniversityBasicInfoVO>> universityBasicInfoByIds = universityFeignClient.getUniversityBasicInfoByIds(universityIds);
        HashMap<Long, UniversityBasicInfoVO> universityBasicInfoVOMap = new HashMap<>();
        universityBasicInfoByIds.getData().forEach(e -> universityBasicInfoVOMap.put(e.getId(), e));

        List<TutorEducationVO> res = new ArrayList<>();
        tutorEducations.forEach(e -> {
            TutorEducationVO tutorEducationVO = BeanUtil.copyProperties(e, TutorEducationVO.class);
            tutorEducationVO.setDegree(TutorDegreeEnum.getNameByValue(e.getDegree()));
            tutorEducationVO.setUniversityBasicInfo(universityBasicInfoVOMap.get(e.getUniversityId()));
            tutorEducationVO.setCertificate(Arrays.asList(e.getCertificate().split(",")));
            res.add(tutorEducationVO);
        });
        return ServerResponseEntity.success(res);
    }

    public ServerResponseEntity<TutorEducationVO> getTutorHighestEducationByTutorId(Long tutorId) {
        List<TutorEducation> tutorEducations = tutorEducationAccess.retrieveTutorEducationByUserId(tutorId);
        if (tutorEducations.isEmpty()) {
            return ServerResponseEntity.showFailMsg("没有学历信息");
        }
        List<TutorEducation> collect = tutorEducations.stream().filter(e -> e.getVerified() == 1).collect(Collectors.toList());
        TutorEducation tutorEducation;
        if (collect.size() == 0) {
            tutorEducation = tutorEducations.stream().max(Comparator.comparing(TutorEducation::getDegree)).orElse(null);
        } else {
            tutorEducation = collect.stream().max(Comparator.comparing(TutorEducation::getDegree)).orElse(null);
        }
        if (tutorEducation == null) {
            return ServerResponseEntity.success();
        }
        log.info("获得最高学历: {}", tutorEducation);
        ServerResponseEntity<UniversityBasicInfoVO> universityBasicInfo = universityFeignClient.getUniversityBasicInfo(tutorEducation.getUniversityId());
        log.info("获得 university 返回: {}", universityBasicInfo.toString());
        TutorEducationVO tutorEducationVO = BeanUtil.copyProperties(tutorEducation, TutorEducationVO.class);
        tutorEducationVO.setDegree(TutorDegreeEnum.getNameByValue(tutorEducation.getDegree()));
        tutorEducationVO.setUniversityBasicInfo(universityBasicInfo.getData());
        return ServerResponseEntity.success(tutorEducationVO);
    }


    public ServerResponseEntity<String> verifyTutorEducation(Long tutorEducationId) {
        TutorEducation tutorEducation = new TutorEducation();
        tutorEducation.setId(tutorEducationId);
        tutorEducation.setVerified(TutorEducationStatusEnum.VERIFY_SUCCESS.getValue());
        tutorEducationAccess.updateTutorEducation(tutorEducation);
        return ServerResponseEntity.success("审核通过！");
    }

    public ServerResponseEntity<String> rejectTutorEducation(Long tutorEducationId) {
        TutorEducation tutorEducation = new TutorEducation();
        tutorEducation.setId(tutorEducationId);
        tutorEducation.setVerified(TutorEducationStatusEnum.VERIFY_FAIL.getValue());
        tutorEducationAccess.updateTutorEducation(tutorEducation);
        return ServerResponseEntity.success("审核不通过！");
    }

     /* END ================================= 以上是导师的学历背景的修改 ================================= */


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