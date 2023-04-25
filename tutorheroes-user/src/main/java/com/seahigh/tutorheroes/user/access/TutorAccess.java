package com.seahigh.tutorheroes.user.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.database.util.PageUtil;
import com.seahigh.tutorheroes.common.utils.Snowflake;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorQueryDTO;
import com.seahigh.tutorheroes.user.access.mapper.TutorMapper;
import com.seahigh.tutorheroes.user.model.tutor.Tutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@Repository
@Slf4j
public class TutorAccess {
    @Resource
    private TutorMapper tutorMapper;

    private final PageUtil<Tutor, TutorQueryDTO> pageUtil = new PageUtil<>();

    private final BaseQueryWrapperFactory<Tutor> queryFactory = new BaseQueryWrapperFactory<>();

    public Tutor insertTutor(Tutor tutor) {
        tutorMapper.insert(tutor);
        return tutor;
    }

    public Tutor retrieveTutorById(Long id) {
        return tutorMapper.selectById(id);
    }

    public List<Tutor> retrieveTutorsByIds(List<Long> tutorIds) {
        if (tutorIds.isEmpty()) {
            return new ArrayList<>();
        }
        QueryWrapper<Tutor> tutorQueryWrapper = queryFactory.getQueryWrapper();
        tutorQueryWrapper.in("id", tutorIds);
        return tutorMapper.selectList(tutorQueryWrapper);
    }

    public Page<Tutor> retrieveTutorPage(PageDTO pageDTO, TutorQueryDTO tutorQueryDTO) {
        Page<Tutor> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());

        QueryWrapper<Tutor> tutorQueryWrapper = pageUtil.retrievePage(pageDTO, tutorQueryDTO);
        return tutorMapper.selectPage(page, tutorQueryWrapper);
    }

    public void updateTutorById(Tutor tutor) {
        if (tutor.getId() == null) return;
        tutorMapper.updateById(tutor);
    }

}
