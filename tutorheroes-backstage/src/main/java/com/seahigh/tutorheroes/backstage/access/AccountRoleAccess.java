package com.seahigh.tutorheroes.backstage.access;

import com.seahigh.tutorheroes.backstage.access.mapper.AccountRoleMapper;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/5/25
 * @description
 */
@Repository
public class AccountRoleAccess {
    @Resource
    private AccountRoleMapper accountRoleMapper;

}
