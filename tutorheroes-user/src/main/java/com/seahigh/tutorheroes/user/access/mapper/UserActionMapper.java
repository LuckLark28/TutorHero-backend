package com.seahigh.tutorheroes.user.access.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.user.DTO.UserActionQueryDTO;
import com.seahigh.tutorheroes.user.VO.UserActionVO;
import com.seahigh.tutorheroes.user.model.UserAction;
import org.apache.ibatis.annotations.Param;

/**
 * @author wangyonggang
 * @date 2023/8/1
 * @description
 */
public interface UserActionMapper extends BaseMapper<UserAction> {
    Page<UserActionVO> iSelectPage(@Param("page") Page<UserAction> page, @Param("query") UserActionQueryDTO userActionQueryDTO);
}
