package com.seahigh.tutorheroes.user.access.tutor;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.user.access.mapper.tutor.TutorAbilityMapMapper;
import com.seahigh.tutorheroes.user.model.tutor.TutorAbilityMap;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/12
 * @description
 */
@Repository
public class TutorAbilityMapAccess {
    @Resource
    private TutorAbilityMapMapper tutorAbilityMapMapper;

    private final BaseQueryWrapperFactory<TutorAbilityMap> queryFactory = new BaseQueryWrapperFactory<>();

    public int insert(TutorAbilityMap tutorAbilityMap) {
        return tutorAbilityMapMapper.insert(tutorAbilityMap);
    }

    public int updateTutorAbilityMapById(TutorAbilityMap tutorAbilityMap) {
        if (tutorAbilityMap.getId() == null) {
            throw new TutorHeroesException("id 不能为空");
        }
        return tutorAbilityMapMapper.updateById(tutorAbilityMap);
    }

    public List<TutorAbilityMap> retrieveTutorAbilityMapByTutorId(Long tutorId) {
        QueryWrapper<TutorAbilityMap> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("tutor_id", tutorId);
        return tutorAbilityMapMapper.selectList(queryWrapper);
    }

    public void insertAbilityById(Long tutorId, List<Long> abilities) {
        for (Long ability : abilities) {
            TutorAbilityMap tutorAbilityMap = new TutorAbilityMap();
            tutorAbilityMap.setTutorId(tutorId);
            tutorAbilityMap.setCourseCategoryId(ability);
            tutorAbilityMapMapper.insert(tutorAbilityMap);
        }
    }

    public int deleteTutorAbilityMapByIds(List<Long> toAddTutorAbilityMapIds) {
        QueryWrapper<TutorAbilityMap> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("id", toAddTutorAbilityMapIds);
        TutorAbilityMap tutorAbilityMap = new TutorAbilityMap();
        tutorAbilityMap.setTimeDeleted(TimeUtils.now());
        return tutorAbilityMapMapper.update(tutorAbilityMap, queryWrapper);
    }
}
