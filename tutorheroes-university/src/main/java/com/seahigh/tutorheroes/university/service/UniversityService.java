package com.seahigh.tutorheroes.university.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.university.DTO.UniversityDTO;
import com.seahigh.tutorheroes.university.DTO.UniversityQueryDTO;
import com.seahigh.tutorheroes.university.VO.UniversityVO;
import com.seahigh.tutorheroes.university.access.UniversityAccess;
import com.seahigh.tutorheroes.university.model.University;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@Service
@Slf4j
public class UniversityService {

    @Resource
    private UniversityAccess universityAccess;

    public void createNewUniversity(UniversityDTO universityDTO) {
        log.info("传进来的参数: {}", universityDTO);
        University university = universityAccess.insertUniversity(BeanUtil.copyProperties(universityDTO, University.class));
    }

    public UniversityBasicInfoVO getUniversityBasicInfo(Long universityId) {
        University university = universityAccess.retrieveUniversityById(universityId);
        return BeanUtil.copyProperties(university, UniversityBasicInfoVO.class);
    }

    public PageVO<UniversityVO> getUniversityInPage(PageDTO pageDTO, UniversityQueryDTO queryDTO) {
        Page<University> universityPage = universityAccess.retrieveUniversityByPage(pageDTO, queryDTO);

        PageVO<UniversityVO> result = new PageVO<>();
        BeanUtil.copyProperties(universityPage, result);
        result.setList(BeanUtil.copyToList(universityPage.getRecords(), UniversityVO.class));

        return result;
    }


    public List<UniversityBasicInfoVO> getUniversityBasicInfoList(String name) {
        List<University> universityList = universityAccess.retrieveUniversityListByFuzzyName(name);
        return BeanUtil.copyToList(universityList, UniversityBasicInfoVO.class);
    }

    public List<UniversityBasicInfoVO> getUniversityBasicInfoByIds(List<Long> universityIds) {
        List<University> universities = universityAccess.retrieveUniversityByIds(universityIds);
        return BeanUtil.copyToList(universities, UniversityBasicInfoVO.class);
    }

    public void updateUniversity(UniversityDTO universityDTO) {
        universityAccess.updateUniversity(BeanUtil.copyProperties(universityDTO, University.class));
    }

    public void deleteUniversity(Long universityId) {
        universityAccess.deleteUniversityById(universityId);
    }
}
