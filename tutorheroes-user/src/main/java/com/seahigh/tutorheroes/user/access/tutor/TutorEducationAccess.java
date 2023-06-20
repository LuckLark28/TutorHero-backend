package com.seahigh.tutorheroes.user.access.tutor;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.user.access.mapper.tutor.TutorEducationMapper;
import com.seahigh.tutorheroes.user.constants.TutorEducationStatusEnum;
import com.seahigh.tutorheroes.user.model.tutor.TutorEducation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@Slf4j
@Repository
public class TutorEducationAccess {

    @Resource
    TutorEducationMapper tutorEducationMapper;

    private final BaseQueryWrapperFactory<TutorEducation> queryFactory = new BaseQueryWrapperFactory<>();

    public TutorEducation insert(TutorEducation tutorEducation) {
        tutorEducationMapper.insert(tutorEducation);
        return tutorEducation;
    }

    public void deleteTutorEducationById(Long id) {
        TutorEducation tutorEducation = new TutorEducation();
        tutorEducation.setTimeDeleted(TimeUtils.now());
        tutorEducation.setId(id);
        log.info("deleteUserEducation: {}", tutorEducation);
        tutorEducationMapper.updateById(tutorEducation);
    }

    public void updateTutorEducation(TutorEducation tutorEducation) {
        if (tutorEducation.getId() == null) {
            throw new RuntimeException("id 不能为空");
        }
        tutorEducationMapper.updateById(tutorEducation);
    }

    public TutorEducation retrieveTutorEducation(Long id) {
        return tutorEducationMapper.selectById(id);
    }

    public List<TutorEducation> retrieveTutorEducationByUserId(Long userId) {
        QueryWrapper<TutorEducation> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("tutor_id", userId);
        return tutorEducationMapper.selectList(queryWrapper);
    }

    public List<TutorEducation> retrieveTutorEducations(List<Long> userIds) {
        QueryWrapper<TutorEducation> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("tutor_id", userIds);
        return tutorEducationMapper.selectList(queryWrapper);
    }

    public List<TutorEducation> retrieveTutorEducationByUniversityAndDegree(Long tutorId, Long universityId, Integer degree) {
        QueryWrapper<TutorEducation> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("tutor_id", tutorId);
        queryWrapper.eq("university_id", universityId);
        queryWrapper.eq("degree", degree);
        return tutorEducationMapper.selectList(queryWrapper);
    }

    public List<TutorEducation> retrieveUnverifiedTutorEducations() {
        QueryWrapper<TutorEducation> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("verified", TutorEducationStatusEnum.WAIT_FOR_VERIFY.getValue());
        return tutorEducationMapper.selectList(queryWrapper);
    }
}
