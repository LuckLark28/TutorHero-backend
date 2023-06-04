package com.seahigh.tutorheroes.backstage.controller.system;

import com.seahigh.tutorheroes.backstage.DTO.AccountDTO;
import com.seahigh.tutorheroes.backstage.VO.AccountVO;
import com.seahigh.tutorheroes.backstage.model.Account;
import com.seahigh.tutorheroes.backstage.service.AccountService;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.security.VO.TokenInfoVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author wangyonggang
 * @date 2023/5/29
 * @description
 */
@RestController
@RequestMapping("/account")
public class AccountController {
    @Resource
    AccountService accountService;

    /**
     * 创建账户
     * @param accountDTO 账户信息
     * @return 账户明文密码，这是唯一一次返回明文密码
     */
    @PostMapping
    public ServerResponseEntity<String> createAccount(@Valid @RequestBody AccountDTO accountDTO) {
        Account newAccount = accountService.createNewAccount(accountDTO);
        return ServerResponseEntity.success(newAccount.getPassword());
    }

    @PostMapping("/reset-password")
    public ServerResponseEntity<String> resetPassword(@RequestBody Long accountId) {
        return accountService.resetPassword(accountId);
    }

    @PutMapping
    public ServerResponseEntity<String> updateAccount(@RequestBody AccountDTO accountDTO) {
        if (accountDTO.getId() == null) {
            return ServerResponseEntity.showFailMsg("账户id不能为空");
        }
        return accountService.updateAccount(accountDTO);
    }

    @DeleteMapping
    public ServerResponseEntity<String> deleteAccount(@RequestParam Long accountId) {
        return accountService.deleteAccount(accountId);
    }

    @PutMapping("/disable")
    public ServerResponseEntity<String> disableAccount(@RequestParam Long accountId) {
        return accountService.disableAccount(accountId);
    }

    @PutMapping("/enable")
    public ServerResponseEntity<String> enableAccount(@RequestParam Long accountId) {
        return accountService.enableAccount(accountId);
    }

    @GetMapping("/self")
    public ServerResponseEntity<AccountVO> getAccount() {
        return accountService.getAccountById(AuthUserContext.get().getId());
    }

    @GetMapping("/page")
    public ServerResponseEntity<PageVO<AccountVO>> getPageAccount(@Valid PageDTO pageDTO, AccountDTO accountDTO) {
        return accountService.getPageAccount(pageDTO, accountDTO);
    }
}
