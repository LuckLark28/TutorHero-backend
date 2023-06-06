package com.seahigh.tutorheroes.user.service.tutor;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorEducationDTO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorEducationVO;
import com.seahigh.tutorheroes.user.access.tutor.TutorEducationAccess;
import com.seahigh.tutorheroes.user.constants.TutorDegreeEnum;
import com.seahigh.tutorheroes.user.constants.TutorEducationStatusEnum;
import com.seahigh.tutorheroes.user.model.tutor.TutorEducation;
import com.seahigh.tutorheroes.user.utils.TutorBeanUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/6/6
 * @description
 */
@Service
@Slf4j
public class TutorEducationService {
    @Resource
    private TutorEducationAccess tutorEducationAccess;
    @Resource
    private UniversityFeignClient universityFeignClient;
    @Resource
    private TutorBeanUtils tutorBeanUtils;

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
        List<TutorEducationVO> res = tutorBeanUtils._mapTutorEducationToVO(tutorEducations);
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
            tutorEducation = tutorEducations.stream().max(Comparator.comparing(TutorEducation::getDegree)).get();
        } else {
            tutorEducation = collect.stream().max(Comparator.comparing(TutorEducation::getDegree)).get();
        }
        ServerResponseEntity<UniversityBasicInfoVO> universityBasicInfo = universityFeignClient.getUniversityBasicInfo(tutorEducation.getUniversityId());
        TutorEducationVO tutorEducationVO = BeanUtil.copyProperties(tutorEducation, TutorEducationVO.class);
        tutorEducationVO.setDegree(TutorDegreeEnum.getNameByValue(tutorEducation.getDegree()));
        tutorEducationVO.setUniversityBasicInfo(universityBasicInfo.getData());
        return ServerResponseEntity.success(tutorEducationVO);
    }

    public ServerResponseEntity<List<TutorEducationVO>> getUnverifiedTutorEducation() {
        List<TutorEducation> tutorEducations = tutorEducationAccess.retrieveUnverifiedTutorEducations();
        if (tutorEducations.size() == 0) {
            return ServerResponseEntity.success(Collections.emptyList());
        }
        return ServerResponseEntity.success(tutorBeanUtils._mapTutorEducationToVO(tutorEducations));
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
        return ServerResponseEntity.success("审核成功驳回！");
    }
}
