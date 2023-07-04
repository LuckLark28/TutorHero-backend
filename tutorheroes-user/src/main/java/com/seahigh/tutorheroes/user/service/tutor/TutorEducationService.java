package com.seahigh.tutorheroes.user.service.tutor;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import com.seahigh.tutorheroes.remote.user.VO.TutorEducationVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorEducationDTO;
import com.seahigh.tutorheroes.user.access.tutor.TutorEducationAccess;
import com.seahigh.tutorheroes.user.constants.TutorDegreeEnum;
import com.seahigh.tutorheroes.user.constants.TutorEducationStatusEnum;
import com.seahigh.tutorheroes.user.model.tutor.Tutor;
import com.seahigh.tutorheroes.user.model.tutor.TutorEducation;
import com.seahigh.tutorheroes.user.model.user.User;
import com.seahigh.tutorheroes.user.utils.TutorBeanUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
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
        log.info("TutorEducationService#saveTutorEducation, tutorEducationDTO: {}", tutorEducationDTO);
        if (tutorEducationDTO.getTutorId() != null && !(Objects.equals(AuthUserContext.get().getSysType(), SystemTypeEnum.PLATFORM.value()))) {
            log.error("非法参数，传入了 tutorId ，但不是管理后台操作");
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
            return ServerResponseEntity.showFailMsg(failMessage);
        }

        log.info("新增学历背景: {}", tmpTutorEducation);
        TutorEducation tutorEducation = tutorEducationAccess.insert(tmpTutorEducation);
        // 请求 university 数据
        log.info("请求 university 数据, universityId: {}", tutorEducation.getUniversityId());
        UniversityBasicInfoVO universityBasicInfo = universityFeignClient.getUniversityBasicInfo(tutorEducation.getUniversityId());
        log.info("获得 university 返回: {}", universityBasicInfo.toString());

        TutorEducationVO tutorEducationVO = tutorBeanUtils.mapModelToTutorEducationVO(tutorEducation, universityBasicInfo);
        return ServerResponseEntity.success(tutorEducationVO);
    }

    public ServerResponseEntity<String> deleteTutorEducation(Long tutorEducationId) {
        log.info("TutorEducationService#deleteTutorEducation, tutorEducationId: {}", tutorEducationId);
        TutorEducation tutorEducation = tutorEducationAccess.retrieveTutorEducation(tutorEducationId);
        if (!Objects.equals(tutorEducation.getTutorId(), AuthUserContext.get().getId()) && !(Objects.equals(AuthUserContext.get().getSysType(), SystemTypeEnum.PLATFORM.value()))) {
            return ServerResponseEntity.showFailMsg("非法操作");
        }
        tutorEducationAccess.deleteTutorEducationById(tutorEducationId);
        return ServerResponseEntity.success("删除成功");
    }

    public ServerResponseEntity<List<TutorEducationVO>> getTutorEducation(Long tutorId, Boolean includeCertificate) {
        List<TutorEducation> tutorEducations = tutorEducationAccess.retrieveTutorEducationByUserId(tutorId);
        if (tutorEducations.size() == 0) {
            return ServerResponseEntity.success(Collections.emptyList());
        }
        List<TutorEducationVO> res = tutorBeanUtils._mapModelToTutorEducationVO(tutorEducations, includeCertificate);
        return ServerResponseEntity.success(res);
    }

    public ServerResponseEntity<TutorEducationVO> getTutorHighestEducationByTutorId(Long tutorId) {
        log.info("TutorEducationService#getTutorHighestEducationByTutorId, tutorId: {}", tutorId);
        List<TutorEducation> tutorEducations = tutorEducationAccess.retrieveTutorEducationByUserId(tutorId);
        log.info("数据库里tutor的学历: {}", tutorEducations);
        if (tutorEducations.isEmpty()) {
            return ServerResponseEntity.success();
        }
        List<TutorEducation> collect = tutorEducations.stream().filter(e -> e.getVerified() == 1).collect(Collectors.toList());
        log.info("已经认证的学历: {}", collect);
        TutorEducation tutorEducation;
        if (collect.size() == 0) {
            // 如果没有已认证的学历，则返回最高学历
            log.info("没有已经认证的学历，返回最高学历");
            Optional<TutorEducation> max = tutorEducations.stream().max(Comparator.comparing(TutorEducation::getDegree));
            if (max.isPresent()) {
                tutorEducation = max.get();
            } else {
                throw new RuntimeException("Tutor状态异常！");
            }
        } else {
            // 如果有已认证的学历，返回已认证的学历中最高的学历
            tutorEducation = collect.stream().max(Comparator.comparing(TutorEducation::getDegree)).get();
        }
        UniversityBasicInfoVO universityBasicInfo = universityFeignClient.getUniversityBasicInfo(tutorEducation.getUniversityId());
        TutorEducationVO tutorEducationVO = tutorBeanUtils.mapModelToTutorEducationVO(tutorEducation, universityBasicInfo);
        return ServerResponseEntity.success(tutorEducationVO);
    }

    public Map<Long, TutorEducationVO> getTutorHighestEducations(List<Long> tutorIds) {
        log.info("TutorEducationService#getTutorHighestEducations, tutorIds: {}", tutorIds);
        List<TutorEducation> tutorEducations = tutorEducationAccess.retrieveTutorEducations(tutorIds);
        Map<Long, List<TutorEducation>> idTutorEducationMap = tutorEducations.stream().collect(Collectors.groupingBy(TutorEducation::getTutorId));
        log.info("数据库里tutor的学历映射: {}", idTutorEducationMap);

        Map<Long, TutorEducation> tutorIdHighestEducationMap = new HashMap<>();
        for (Map.Entry<Long, List<TutorEducation>> longListEntry : idTutorEducationMap.entrySet()) {
            List<TutorEducation> tutorEducationList = longListEntry.getValue();
            Optional<TutorEducation> max = tutorEducationList.stream().max(Comparator.comparing(TutorEducation::getDegree));
            if (max.isPresent()) {
                tutorIdHighestEducationMap.put(longListEntry.getKey(), max.get());
            } else {
                throw new RuntimeException("Tutor状态异常！");
            }
        }

        Map<Long, TutorEducationVO> res = new HashMap<>();
        List<Long> universityIds = tutorIdHighestEducationMap.values().stream().map(TutorEducation::getUniversityId).collect(Collectors.toList());
        List<UniversityBasicInfoVO> universityBasicInfoByIds = universityFeignClient.getUniversityBasicInfoByIds(universityIds);
        Map<Long, UniversityBasicInfoVO> idUniversityBasicInfoMap = universityBasicInfoByIds.stream().collect(Collectors.toMap(UniversityBasicInfoVO::getId, Function.identity()));

        for (TutorEducation value : tutorIdHighestEducationMap.values()) {
            TutorEducationVO tutorEducationVO = tutorBeanUtils.mapModelToTutorEducationVO(value, idUniversityBasicInfoMap.get(value.getUniversityId()));
            res.put(value.getTutorId(), tutorEducationVO);
        }
        return res;
    }

    /**
     * 获取所有没有审核的学历
     */
    public ServerResponseEntity<List<TutorEducationVO>> getUnverifiedTutorEducation() {
        List<TutorEducation> tutorEducations = tutorEducationAccess.retrieveUnverifiedTutorEducations();
        if (tutorEducations.size() == 0) {
            return ServerResponseEntity.success(Collections.emptyList());
        }
        return ServerResponseEntity.success(tutorBeanUtils._mapModelToTutorEducationVO(tutorEducations, true));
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
