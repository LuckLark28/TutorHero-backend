package com.seahigh.tutorheroes.payment.access.wallet;

import com.seahigh.tutorheroes.payment.access.mapper.wallet.WalletAccountMapper;
import com.seahigh.tutorheroes.payment.model.wallet.WalletAccount;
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

    public void updateWalletAccount(WalletAccount walletAccount) {
        walletAccountMapper.updateById(walletAccount);
    }

    public WalletAccount retrieveWalletAccount(Long userId) {
        return walletAccountMapper.selectById(userId);

    }

    public void create(Long userId) {
        WalletAccount walletAccount = new WalletAccount();
        walletAccount.setId(userId);
        walletAccountMapper.insert(walletAccount);
    }
}
