package com.seahigh.tutorheroes.wallet.access;

import com.seahigh.tutorheroes.wallet.access.mapper.WalletAccountMapper;
import com.seahigh.tutorheroes.wallet.model.WalletAccount;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/5/17
 * @description
 */
@Repository
public class WalletAccountAccess {
    @Resource
    private WalletAccountMapper walletAccountMapper;

    public Boolean updateWalletAccount(WalletAccount walletAccount) {
        return walletAccountMapper.updateById(walletAccount) > 0;
    }

    public WalletAccount retrieveWalletAccount(Long userId) {
        return walletAccountMapper.selectById(userId);

    }
}
