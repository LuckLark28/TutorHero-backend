package com.seahigh.tutorheroes.user.access;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.user.DTO.UserActionQueryDTO;
import com.seahigh.tutorheroes.user.VO.UserActionVO;
import com.seahigh.tutorheroes.user.access.mapper.UserActionMapper;
import com.seahigh.tutorheroes.user.model.UserAction;
import com.seahigh.tutorheroes.user.model.user.User;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/8/1
 * @description
 */
@Repository
public class UserActionAccess {
    @Resource
    private UserActionMapper userActionMapper;

    public void insert(UserAction userAction) {
        userActionMapper.insert(userAction);
    }

    public Page<UserActionVO> selectPage(PageDTO pageDTO, UserActionQueryDTO userActionQueryDTO) {
        Page<UserAction> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());
        return userActionMapper.iSelectPage(page, userActionQueryDTO);
    }
}
