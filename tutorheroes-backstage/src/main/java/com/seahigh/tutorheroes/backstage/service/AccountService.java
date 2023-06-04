package com.seahigh.tutorheroes.backstage.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.backstage.DTO.AccountDTO;
import com.seahigh.tutorheroes.backstage.VO.AccountVO;
import com.seahigh.tutorheroes.backstage.access.AccountAccess;
import com.seahigh.tutorheroes.backstage.constant.AccountStatusEnum;
import com.seahigh.tutorheroes.backstage.model.Account;
import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.security.TokenManager;
import com.seahigh.tutorheroes.security.VO.TokenInfoVO;
import com.seahigh.tutorheroes.security.bo.TokenInfoBO;
import com.seahigh.tutorheroes.security.bo.UserInfoInTokenBO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Random;

/**
 * @author wangyonggang
 * @date 2023/5/25
 * @description
 */
@Service
public class AccountService {
    @Resource
    private AccountAccess accountAccess;
    @Resource
    private TokenManager tokenManager;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public ServerResponseEntity<TokenInfoVO> login(AccountDTO accountDTO) {
        Account account;
        if (accountDTO.getEmail() != null) {
            account = accountAccess.retrieveAccountByEmail(accountDTO.getEmail());
        } else {
            account = accountAccess.retrieveAccountByPhone(accountDTO.getPhone());
        }
        if (account == null) {
            return ServerResponseEntity.showFailMsg("账号不存在");
        }
        if (!encoder.matches(accountDTO.getPassword(), account.getPassword())) {
            return ServerResponseEntity.showFailMsg("密码错误");
        }

        UserInfoInTokenBO userInfoInTokenBO = new UserInfoInTokenBO();
        userInfoInTokenBO.setSysType(SystemTypeEnum.PLATFORM.value());
        userInfoInTokenBO.setId(account.getId());

        TokenInfoBO tokenInfoBO = tokenManager.storeAccessToken(userInfoInTokenBO);
        TokenInfoVO tokenInfoVO = BeanUtil.copyProperties(tokenInfoBO, TokenInfoVO.class);

        return ServerResponseEntity.success(tokenInfoVO);
    }

    public Account createNewAccount(AccountDTO accountDTO) {
        String password = _generatePassword();
        String encodedPassword = encoder.encode(password);
        Account account = BeanUtil.copyProperties(accountDTO, Account.class);
        account.setPassword(encodedPassword);
        accountAccess.createAccount(account);
        // 这是唯一一次返回明文密码的地方
        account.setPassword(password);
        return account;
    }

    public ServerResponseEntity<String> resetPassword(Long accountId) {
        Account storedAccount = accountAccess.retrieveAccountById(accountId);
        if (storedAccount == null) {
            return ServerResponseEntity.showFailMsg("账号不存在");
        }

        String password = _generatePassword();
        String encodedPassword = encoder.encode(password);

        Account account = new Account();
        account.setId(accountId);
        account.setPassword(encodedPassword);
        if (accountAccess.updateAccountById(account)) {
            return ServerResponseEntity.success(password);
        }
        return ServerResponseEntity.showFailMsg("修改密码失败");
    }

    public ServerResponseEntity<String> updateAccount(AccountDTO accountDTO) {
        accountDTO.setPassword(null);
        if (accountAccess.updateAccountById(BeanUtil.copyProperties(accountDTO, Account.class))) {
            return ServerResponseEntity.success("更新成功");
        }
        return ServerResponseEntity.showFailMsg("更新失败");
    }

    public ServerResponseEntity<String> disableAccount(Long accountId) {
        Account account = new Account();
        account.setId(accountId);
        account.setStatus(AccountStatusEnum.DISABLE.getValue());
        if (accountAccess.updateAccountById(account)) {
            return ServerResponseEntity.success("禁用成功");
        }
        return ServerResponseEntity.showFailMsg("禁用失败");
    }

    public ServerResponseEntity<String> enableAccount(Long accountId) {
        Account account = new Account();
        account.setId(accountId);
        account.setStatus(AccountStatusEnum.NORMAL.getValue());
        if (accountAccess.updateAccountById(account)) {
            return ServerResponseEntity.success("恢复成功");
        }
        return ServerResponseEntity.showFailMsg("恢复失败");
    }

    public ServerResponseEntity<String> deleteAccount(Long accountId) {
        if (accountAccess.deleteAccountById(accountId)) {
            return ServerResponseEntity.success("删除成功");
        }
        return ServerResponseEntity.showFailMsg("删除失败");
    }

    public String _generatePassword() {
        return String.valueOf(new Random().nextInt(899999) + 100000);
    }

    public ServerResponseEntity<AccountVO> getAccountById(Long accountId) {
        Account account = accountAccess.retrieveAccountById(accountId);
        return ServerResponseEntity.success(BeanUtil.copyProperties(account, AccountVO.class));
    }

    public ServerResponseEntity<PageVO<AccountVO>> getPageAccount(PageDTO pageDTO, AccountDTO accountDTO) {
        PageVO<AccountVO> pageVO = new PageVO<>();
        Page<Account> accountPage = accountAccess.retrieveUserPage(pageDTO, accountDTO);
        List<Account> records = accountPage.getRecords();
        BeanUtil.copyProperties(accountPage, pageVO);
        pageVO.setList(BeanUtil.copyToList(records, AccountVO.class));
        return ServerResponseEntity.success(pageVO);
    }

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        System.out.println(encoder.encode("123456"));
    }
}
