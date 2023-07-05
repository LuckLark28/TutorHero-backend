package com.seahigh.tutorheroes.user.access.tutor;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.user.access.mapper.tutor.TutorInvitationLogMapper;
import com.seahigh.tutorheroes.user.model.user.TutorInvitationLog;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/6/13
 * @description
 */
@Repository
public class TutorInvitationLogAccess {
    @Resource
    private TutorInvitationLogMapper tutorInvitationLogMapper;

    private final BaseQueryWrapperFactory<TutorInvitationLog> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    public TutorInvitationLog create(TutorInvitationLog tutorInvitationLog) {
        tutorInvitationLogMapper.insert(tutorInvitationLog);
        return tutorInvitationLog;
    }

    public TutorInvitationLog retrieveById(Long id) {
        return tutorInvitationLogMapper.selectById(id);
    }

    public Integer countInviteeByInviterId(Long userId) {
        QueryWrapper<TutorInvitationLog> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("inviter_id", userId);
        return Math.toIntExact(tutorInvitationLogMapper.selectCount(queryWrapper));
    }
}
