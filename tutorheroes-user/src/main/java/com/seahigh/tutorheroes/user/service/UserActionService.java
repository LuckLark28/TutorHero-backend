package com.seahigh.tutorheroes.user.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.utils.IpHelper;
import com.seahigh.tutorheroes.user.DTO.UserActionDTO;
import com.seahigh.tutorheroes.user.DTO.UserActionQueryDTO;
import com.seahigh.tutorheroes.user.VO.UserActionVO;
import com.seahigh.tutorheroes.user.access.UserActionAccess;
import com.seahigh.tutorheroes.user.model.UserAction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/8/1
 * @description
 */
@Service
@Slf4j
public class UserActionService {
    @Resource
    private UserActionAccess userActionAccess;

    public void createNewUserAction(UserActionDTO userActionDTO) {
        String ipAddress = IpHelper.getIpAddr();
        UserAction userAction = BeanUtil.copyProperties(userActionDTO, UserAction.class);
        userAction.setIp(ipAddress);
        userActionAccess.insert(userAction);
    }

    public PageVO<UserActionVO> getUserActionsPage(PageDTO pageDTO, UserActionQueryDTO userActionQueryDTO) {
        log.info(userActionQueryDTO.toString());
        Page<UserActionVO> userActionPage = userActionAccess.selectPage(pageDTO, userActionQueryDTO);
        PageVO<UserActionVO> pageVO = new PageVO<>();
        BeanUtil.copyProperties(userActionPage, pageVO);
        pageVO.setList(userActionPage.getRecords());
        return pageVO;
    }
}
