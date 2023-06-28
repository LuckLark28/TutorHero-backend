package com.seahigh.tutorheroes.wallet.service;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.remote.payment.feign.PaymentFeignClient;
import com.seahigh.tutorheroes.remote.payment.model.Payment;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.wallet.VO.WalletAccountVO;
import com.seahigh.tutorheroes.wallet.access.WalletAccountAccess;
import com.seahigh.tutorheroes.wallet.constant.BalanceOperationEnum;
import com.seahigh.tutorheroes.wallet.model.WalletAccount;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/5/17
 * @description
 */
@Service
public class WalletAccountService {
    @Resource
    private WalletAccountAccess walletAccountAccess;
    @Resource
    private PaymentFeignClient paymentFeignClient;

    @GlobalTransactional
    @Transactional(rollbackFor = Exception.class)
    public String addTutorIncomeToWallet(BigDecimal amount, Long userId) {
        // TODO 加锁
        if (!_updateBalance(amount, userId, BalanceOperationEnum.ADD)) {
            // TODO 报警
            throw new RuntimeException("更新余额失败");
        }

        Payment payment = new Payment();
        payment.setUserId(AuthUserContext.get().getId());
        payment.setTotalAmount(amount);
        paymentFeignClient.addTutorIncome(payment);

        return "OK";
    }

    @GlobalTransactional
    @Transactional(rollbackFor = Exception.class)
    public String withdrawBalance(BigDecimal amount, Long userId) {
        // TODO 加锁
        if (!_updateBalance(amount, userId, BalanceOperationEnum.SUBTRACT)) {
            // TODO 报警
            throw new RuntimeException("更新余额失败");
        }

        Payment payment = new Payment();
        payment.setUserId(AuthUserContext.get().getId());
        payment.setTotalAmount(amount);
        paymentFeignClient.withdrawFromWallet(payment);

        return "OK";
    }

    @GlobalTransactional
    @Transactional(rollbackFor = Exception.class)
    public String spendOnOrder(BigDecimal amount, Long userId) {
        // TODO 加锁
        if (!_updateBalance(amount, userId, BalanceOperationEnum.SUBTRACT)) {
            // TODO 报警
            throw new RuntimeException("更新余额失败");
        }
        Payment payment = new Payment();
        payment.setUserId(AuthUserContext.get().getId());
        payment.setTotalAmount(amount);
        paymentFeignClient.spendOnOrder(payment);
        return "OK";
    }

    public String addOrderRefund(BigDecimal amount, Long userId) {
        if (!_updateBalance(amount, userId, BalanceOperationEnum.ADD)) {
            // TODO 报警
            throw new RuntimeException("更新余额失败");
        }
        Payment payment = new Payment();
        payment.setUserId(AuthUserContext.get().getId());
        payment.setTotalAmount(amount);
        paymentFeignClient.orderRefund(payment);
        return "OK";
    }

    public WalletAccountVO getBalance(Long userId) {
        WalletAccount walletAccount = walletAccountAccess.retrieveWalletAccount(userId);
        if (walletAccount == null) {
            throw new TutorHeroesException("用户账户异常！");
        }
        return BeanUtil.copyProperties(walletAccount, WalletAccountVO.class);
    }

    private Boolean _updateBalance(BigDecimal amount, Long userId, BalanceOperationEnum operation) {
        WalletAccount walletAccount = walletAccountAccess.retrieveWalletAccount(userId);
        if (walletAccount.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("余额不足");
        }
        switch (operation) {
            case ADD:
                walletAccount.setBalance(walletAccount.getBalance().add(amount));
                break;
            case SUBTRACT:
                walletAccount.setBalance(walletAccount.getBalance().subtract(amount));
                break;
        }
        return walletAccountAccess.updateWalletAccount(walletAccount);

    }

    public String addTopUp(BigDecimal amount, Long userId) {
        if (!_updateBalance(amount, userId, BalanceOperationEnum.ADD)) {
            // TODO 报警
            throw new RuntimeException("更新余额失败");
        }
        return "OK";
    }
}
