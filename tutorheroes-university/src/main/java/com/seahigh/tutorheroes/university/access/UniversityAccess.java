package com.seahigh.tutorheroes.university.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.util.PageUtil;
import com.seahigh.tutorheroes.university.DTO.UniversityDTO;
import com.seahigh.tutorheroes.university.DTO.UniversityQueryDTO;
import com.seahigh.tutorheroes.university.access.mapper.UniversityMapper;
import com.seahigh.tutorheroes.university.model.University;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@Repository
@Slf4j
public class UniversityAccess {

    @Resource
    private UniversityMapper universityMapper;

    private final PageUtil<University, UniversityQueryDTO> pageUtil = new PageUtil<>();

    public University retrieveUniversityById(Long universityId) {
        return universityMapper.selectById(universityId);
    }

    public University insertUniversity(University university) {
        universityMapper.insert(university);
        return university;
    }

    public List<University> retrieveAllUniversity() {
        return universityMapper.selectList(null);
    }

    public Page<University> retrieveUniversityByPage(PageDTO pageDTO, UniversityQueryDTO pageQueryDTO) {

        Page<University> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());

        QueryWrapper<University> userQueryWrapper = pageUtil.retrievePage(pageDTO, pageQueryDTO);

        return universityMapper.selectPage(page, userQueryWrapper);
    }

    public List<University> retrieveUniversityListByFuzzyName(String name) {
        return universityMapper.selectList(new QueryWrapper<University>().like("chinese_name", name).or().like("english_name", name).last("limit 100"));
    }

    public void updateUniversity(University university) {
        log.info(university.getId().toString());
        universityMapper.updateById(university);
    }

    public void deleteUniversityById(Long universityId) {
        University university = new University();
        university.setId(universityId);
        university.setTimeDeleted(System.currentTimeMillis()/1000);
        universityMapper.updateById(university);
    }

    public List<University> retrieveUniversityByIds(List<Long> universityIds) {
        return universityMapper.selectBatchIds(universityIds);
    }
}
