package com.seahigh.tutorheroes.payment.util;

import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.payment.access.payment.PaymentAccess;
import com.seahigh.tutorheroes.payment.access.wallet.WalletAccountAccess;
import com.seahigh.tutorheroes.payment.constant.wallet.BalanceOperationEnum;
import com.seahigh.tutorheroes.payment.model.wallet.WalletAccount;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentMethodEnum;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentTypeEnum;
import com.seahigh.tutorheroes.remote.payment.model.Payment;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/7/5
 * @description
 */
@Component
public class WalletUtil {

    @Resource
    private WalletAccountAccess walletAccountAccess;
    @Resource
    private PaymentAccess paymentAccess;

    public void updateCoolingOffWallet(BigDecimal amount, Long userId, BalanceOperationEnum operation) {
        WalletAccount walletAccount = walletAccountAccess.retrieveWalletAccount(userId);
        if (operation == BalanceOperationEnum.SUBTRACT && walletAccount.getCoolingOff().compareTo(amount) < 0) {
            throw new RuntimeException("冻结余额不足");
        }
        switch (operation) {
            case ADD:
                walletAccount.setCoolingOff(walletAccount.getCoolingOff().add(amount));
                break;
            case SUBTRACT:
                walletAccount.setCoolingOff(walletAccount.getCoolingOff().subtract(amount));
                break;
        }
        walletAccountAccess.updateWalletAccount(walletAccount);
    }

    public void updateBalance(BigDecimal amount, Long userId, BalanceOperationEnum operation) {
        WalletAccount walletAccount = walletAccountAccess.retrieveWalletAccount(userId);
        if (operation == BalanceOperationEnum.SUBTRACT && walletAccount.getBalance().compareTo(amount) < 0) {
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
        walletAccountAccess.updateWalletAccount(walletAccount);
    }



    public Payment newWalletPayment(Long orderId, BigDecimal priceToPay, PaymentTypeEnum paymentTypeEnum, Long userId) {
        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setTotalAmount(priceToPay);
        payment.setUserId(userId);
        payment.setPaymentType(paymentTypeEnum.getValue());
        if (paymentTypeEnum != PaymentTypeEnum.BILL_TO_WALLET && paymentTypeEnum != PaymentTypeEnum.REFUND_TO_WALLET && paymentTypeEnum != PaymentTypeEnum.WITHDRAW) {
            payment.setPaymentMethod(PaymentMethodEnum.WALLET_PAY.getValue());
        }
        paymentAccess.create(payment);
        return payment;
    }

    public void checkBalanceEnough(BigDecimal amount, Long userId) {
        WalletAccount walletAccount = walletAccountAccess.retrieveWalletAccount(userId);
        if (walletAccount == null) {
            throw new TutorHeroesException("用户账户异常！");
        } else if (walletAccount.getBalance().compareTo(amount) < 0) {
            throw new TutorHeroesException("余额不足！");
        }
    }
}
