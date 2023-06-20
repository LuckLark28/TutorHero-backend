package com.seahigh.tutorheroes.user.access.tutor;

import com.seahigh.tutorheroes.user.access.mapper.tutor.TutorStatisticsMapper;
import com.seahigh.tutorheroes.user.model.tutor.TutorStatistics;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/6/6
 * @description
 */
@Repository
public class TutorStatisticsAccess {
    @Resource
    private TutorStatisticsMapper tutorStatisticsMapper;

    public void createNew(Long tutorId) {
        TutorStatistics tutorStatistics = new TutorStatistics();
        tutorStatistics.setId(tutorId);
        tutorStatisticsMapper.insert(tutorStatistics);
    }

    public TutorStatistics retrieveTutorStatistics(Long tutorId) {
        return tutorStatisticsMapper.selectById(tutorId);
    }
}
