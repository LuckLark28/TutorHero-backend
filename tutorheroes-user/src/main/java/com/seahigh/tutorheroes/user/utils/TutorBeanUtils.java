package com.seahigh.tutorheroes.user.utils;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import com.seahigh.tutorheroes.remote.user.VO.TutorEducationVO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorVO;
import com.seahigh.tutorheroes.user.constants.GenderEnum;
import com.seahigh.tutorheroes.user.constants.TutorDegreeEnum;
import com.seahigh.tutorheroes.user.constants.TutorLevelEnum;
import com.seahigh.tutorheroes.user.model.tutor.Tutor;
import com.seahigh.tutorheroes.user.model.tutor.TutorEducation;
import com.seahigh.tutorheroes.user.model.user.User;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/6/6
 * @description 一些通用的工具函数
 */
@Component
public class TutorBeanUtils {
    @Resource
    private UniversityFeignClient universityFeignClient;

    /**
     * 这里不允许 for 循环, 会导致性能问题
     * @param tutorEducations 从数据库中查出来的数据
     * @return 转换后的数据
     */
    public List<TutorEducationVO> _mapModelToTutorEducationVO(List<TutorEducation> tutorEducations, Boolean includeCertificate) {
        List<Long> universityIds = tutorEducations.stream().map(TutorEducation::getUniversityId).collect(Collectors.toList());

        // 请求 university 数据, 如果没有数据, let it crash
        List<UniversityBasicInfoVO> universityBasicInfos = universityFeignClient.getUniversityBasicInfoByIds(universityIds);
        HashMap<Long, UniversityBasicInfoVO> universityBasicInfoVOMap = new HashMap<>();
        universityBasicInfos.forEach(e -> universityBasicInfoVOMap.put(e.getId(), e));

        List<TutorEducationVO> res = new ArrayList<>();
        tutorEducations.forEach(e -> {
            TutorEducationVO tutorEducationVO = BeanUtil.copyProperties(e, TutorEducationVO.class);
            tutorEducationVO.setDegree(TutorDegreeEnum.getNameByValue(e.getDegree()));
            tutorEducationVO.setUniversityBasicInfo(universityBasicInfoVOMap.get(e.getUniversityId()));
            if (includeCertificate) {
                tutorEducationVO.setCertificate(Arrays.asList(e.getCertificate().split(",")));
            }
            res.add(tutorEducationVO);
        });
        return res;
    }

    public TutorVO mapModelToTutorVO(Tutor tutor, User user) {
        TutorVO tutorVO = BeanUtil.copyProperties(tutor, TutorVO.class);
        tutorVO.setNickname(user.getNickname());
        tutorVO.setAvatar(user.getAvatar());
        tutorVO.setLevel(TutorLevelEnum.getLevelByValue(tutor.getLevel()));
        tutorVO.setLanguages(tutor.getLanguages().split(","));
        tutorVO.setGender(GenderEnum.getByValue(user.getGender()).getName());
        return tutorVO;
    }

    public TutorBasicInfoVO mapModelToTutorBasicInfoVO(User user, Tutor tutor) {
        TutorBasicInfoVO tutorBasicInfoVO = BeanUtil.copyProperties(user, TutorBasicInfoVO.class);
        tutorBasicInfoVO.setLevel(TutorLevelEnum.getLevelByValue(tutor.getLevel()));
        tutorBasicInfoVO.setGender(GenderEnum.getByValue(user.getGender()).getName());
        return tutorBasicInfoVO;
    }

    public TutorEducationVO mapModelToTutorEducationVO(TutorEducation tutorEducation, UniversityBasicInfoVO universityBasicInfo) {
        TutorEducationVO tutorEducationVO = BeanUtil.copyProperties(tutorEducation, TutorEducationVO.class);
        tutorEducationVO.setDegree(TutorDegreeEnum.getNameByValue(tutorEducation.getDegree()));
        tutorEducationVO.setUniversityBasicInfo(universityBasicInfo);
        return tutorEducationVO;
    }
}
