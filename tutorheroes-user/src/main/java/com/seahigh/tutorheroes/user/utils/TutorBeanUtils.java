package com.seahigh.tutorheroes.user.utils;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import com.seahigh.tutorheroes.user.VO.tutor.TutorEducationVO;
import com.seahigh.tutorheroes.user.constants.TutorDegreeEnum;
import com.seahigh.tutorheroes.user.model.tutor.TutorEducation;
import org.springframework.context.annotation.Bean;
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

    public List<TutorEducationVO> _mapTutorEducationToVO(List<TutorEducation> tutorEducations) {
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
        return res;
    }
}
