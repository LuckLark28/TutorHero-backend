package com.seahigh.tutorheroes.backstage.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.backstage.DTO.AccountDTO;
import com.seahigh.tutorheroes.backstage.access.mapper.AccountMapper;
import com.seahigh.tutorheroes.backstage.model.Account;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.database.util.PageUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.remote.user.DTO.UserQueryDTO;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/5/25
 * @description
 */
@Repository
public class AccountAccess {
    @Resource
    private AccountMapper accountMapper;

    private final BaseQueryWrapperFactory<Account> queryFactory = new BaseQueryWrapperFactory<>();

    private final PageUtil<Account, AccountDTO> pageUtil = new PageUtil<>();

    public Account createAccount(Account account) {
        accountMapper.insert(account);
        return account;
    }

    public boolean updateAccountById(Account account) {
        return accountMapper.updateById(account) > 0;
    }

    public boolean deleteAccountById(Long accountId) {
        Account account = new Account();
        account.setId(accountId);
        account.setTimeDeleted(TimeUtils.now());
        return accountMapper.updateById(account) > 0;
    }

    public Account retrieveAccountByEmail(String email) {
        QueryWrapper<Account> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("email", email);
        return accountMapper.selectOne(queryWrapper);
    }

    public Account retrieveAccountByPhone(String phone) {
        QueryWrapper<Account> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("phone", phone);
        return accountMapper.selectOne(queryWrapper);
    }

    public Account retrieveAccountById(Long id) {
        QueryWrapper<Account> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("id", id);
        return accountMapper.selectOne(queryWrapper);
    }

    public Page<Account> retrieveUserPage(PageDTO pageDTO, AccountDTO accountDTO) {
        Page<Account> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());

        QueryWrapper<Account> userQueryWrapper = pageUtil.retrievePage(pageDTO, accountDTO);

        return accountMapper.selectPage(page, userQueryWrapper);
    }
}
