package com.seahigh.tutorheroes.user.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorDTO;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorEducationDTO;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorQueryDTO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorEducationVO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorVO;
import com.seahigh.tutorheroes.user.access.TutorAccess;
import com.seahigh.tutorheroes.user.access.TutorEducationAccess;
import com.seahigh.tutorheroes.user.access.UserAccess;
import com.seahigh.tutorheroes.user.constants.TutorDegreeEnum;
import com.seahigh.tutorheroes.user.constants.TutorEducationStatusEnum;
import com.seahigh.tutorheroes.user.constants.TutorLevelEnum;
import com.seahigh.tutorheroes.user.model.tutor.Tutor;
import com.seahigh.tutorheroes.user.model.tutor.TutorEducation;
import com.seahigh.tutorheroes.user.model.user.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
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
    private UniversityFeignClient universityFeignClient;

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
    public ServerResponseEntity<TutorVO> becomeTutorStepOne(TutorDTO tutorDTO) {
        Tutor tutor = new Tutor();
        tutor.setBiography(tutorDTO.getBiography());
        tutor.setLanguages(String.join(",", tutorDTO.getLanguages()));
        tutor.setId(AuthUserContext.get().getId());
        tutor.setStatus(1);

        tutorAccess.insertTutor(tutor);

        return ServerResponseEntity.success(BeanUtil.copyProperties(tutor, TutorVO.class));
    }

    /**
     * 成为导师第二步，完善个人的学历背景
     */
    public ServerResponseEntity<TutorVO> becomeTutorStepTwo(TutorDTO tutorDTO) {
        Tutor tutor = new Tutor();
        tutor.setId(AuthUserContext.get().getId());
        tutor.setName(tutorDTO.getName());
        // TODO AbilityCode 的处理逻辑
        tutorAccess.updateTutorById(tutor);
        return ServerResponseEntity.success(BeanUtil.copyProperties(tutor, TutorVO.class));
    }

    /**
     * 成为 导师 第三步，完成tutor的注册
     * @return
     */
    public ServerResponseEntity<String> becomeTutorStepThree() {
        User user = new User();
        user.setId(AuthUserContext.get().getId());
        user.setIsTutor(true);
        userAccess.updateUserById(user);
        return ServerResponseEntity.success("注册成功");
    }

    public ServerResponseEntity<TutorEducationVO> saveTutorEducation(TutorEducationDTO tutorEducationDTO) {
        if (!Objects.equals(tutorEducationDTO.getTutorId(), AuthUserContext.get().getId()) && !(Objects.equals(AuthUserContext.get().getSysType(), SystemTypeEnum.PLATFORM.value()))) {
            return ServerResponseEntity.showFailMsg("非法操作");
        } else if (tutorEducationDTO.getTutorId() == null) {
            tutorEducationDTO.setTutorId(AuthUserContext.get().getId());
        }

        TutorEducation tmpTutorEducation = BeanUtil.copyProperties(tutorEducationDTO, TutorEducation.class);
        tmpTutorEducation.setCertificate(String.join(",", tutorEducationDTO.getCertificate()));

        // 查看有没有重复的学历
        List<TutorEducation> tutorEducations = tutorEducationAccess.retrieveTutorEducationByUniversityAndDegree(tutorEducationDTO.getTutorId(), tutorEducationDTO.getUniversityId(), tutorEducationDTO.getDegree());
        if (tutorEducations.size() > 0) {
            return ServerResponseEntity.showFailMsg(StrUtil.format("已经存在{}-{}的学历", tutorEducationDTO.getMajor(), TutorDegreeEnum.getNameByValue(tutorEducationDTO.getDegree())));
        }

        TutorEducation tutorEducation = tutorEducationAccess.insert(tmpTutorEducation);
        TutorEducationVO tutorEducationVO = BeanUtil.copyProperties(tutorEducation, TutorEducationVO.class);
        // 请求 university 数据
        ServerResponseEntity<UniversityBasicInfoVO> universityBasicInfo = universityFeignClient.getUniversityBasicInfo(tutorEducation.getUniversityId());
        log.info(universityBasicInfo.toString());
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

    public ServerResponseEntity<List<TutorEducationVO>> getTutorEducationByUserId(Long userId) {
        List<TutorEducation> tutorEducations = tutorEducationAccess.retrieveTutorEducationByUserId(userId);

        List<Long> universityIds = tutorEducations.stream().map(TutorEducation::getUniversityId).collect(Collectors.toList());

        // 请求 university 数据
        ServerResponseEntity<List<UniversityBasicInfoVO>> universityBasicInfoByIds = universityFeignClient.getUniversityBasicInfoByIds(universityIds);
        HashMap<Long, UniversityBasicInfoVO> universityBasicInfoVOMap = new HashMap<>();
        universityBasicInfoByIds.getData().forEach(e -> {
            universityBasicInfoVOMap.put(e.getId(), e);
        });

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
}