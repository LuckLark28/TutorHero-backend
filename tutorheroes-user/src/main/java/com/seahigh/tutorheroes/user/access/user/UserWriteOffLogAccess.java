package com.seahigh.tutorheroes.user.access.user;

import com.seahigh.tutorheroes.user.access.mapper.user.UserWriteOffLogMapper;
import com.seahigh.tutorheroes.user.model.user.UserWriteOffLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

@Repository
@Slf4j
public class UserWriteOffLogAccess {
    @Resource
    private UserWriteOffLogMapper userWriteOffLogMapper;

    public void insertUserWriteOffLog(Long userId, String leaveReasonSelect, String leaveReason) {
        UserWriteOffLog userWriteOffLog = new UserWriteOffLog();
        userWriteOffLog.setUserId(userId);
        userWriteOffLog.setLeaveReasonSelect(leaveReasonSelect);
        userWriteOffLog.setLeaveReason(leaveReason);
        userWriteOffLogMapper.insert(userWriteOffLog);
    }
}
