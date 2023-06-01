package com.seahigh.tutorheroes.backstage.access;

import com.seahigh.tutorheroes.backstage.access.mapper.AccountDepartmentMapper;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/5/25
 * @description
 */
@Repository
public class AccountDepartmentAccess {
    @Resource
    private AccountDepartmentMapper accountDepartmentMapper;
}
