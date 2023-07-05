package com.seahigh.tutorheroes.payment.service.wallet;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.payment.VO.wallet.WalletAccountVO;
import com.seahigh.tutorheroes.payment.access.payment.PaymentAccess;
import com.seahigh.tutorheroes.payment.access.wallet.WalletAccountAccess;
import com.seahigh.tutorheroes.payment.constant.wallet.BalanceOperationEnum;
import com.seahigh.tutorheroes.payment.constant.wallet.MagicValue;
import com.seahigh.tutorheroes.payment.model.wallet.WalletAccount;
import com.seahigh.tutorheroes.payment.service.coupon.CouponService;
import com.seahigh.tutorheroes.payment.task.TaskEnum;
import com.seahigh.tutorheroes.remote.business.DTO.EmailDTO;
import com.seahigh.tutorheroes.remote.business.feign.EmailFeignClient;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.constant.DemandStatusEnum;
import com.seahigh.tutorheroes.remote.order.feign.DemandFeignClient;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import com.seahigh.tutorheroes.remote.order.model.Demand;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentMethodEnum;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentTypeEnum;
import com.seahigh.tutorheroes.remote.payment.model.Payment;
import com.seahigh.tutorheroes.security.AuthUserContext;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author wangyonggang
 * @date 2023/5/17
 * @description
 */
@Service
@Slf4j
public class WalletAccountService {
    @Resource
    private WalletAccountAccess walletAccountAccess;
    @Resource
    private OrderFeignClient orderFeignClient;
    @Resource
    private PaymentAccess paymentAccess;
    @Resource
    private CouponService couponService;
    @Resource
    private EmailFeignClient emailFeignClient;
    @Resource
    private DemandFeignClient demandFeignClient;

    private final ReentrantLock lock = new ReentrantLock();

    public void createWalletAccount(Long userId) {
        walletAccountAccess.create(userId);
    }

    @SneakyThrows
    @Transactional(rollbackFor = Exception.class)
    @GlobalTransactional
    public String balancePay(Long orderId) {
        if (lock.tryLock(500, TimeUnit.MILLISECONDS)) {
            try {
                // 拿到订单信息
                OrderBasicInfoVO orderBasicInfo = orderFeignClient.getOrderBasicInfo(orderId).getData();
                if (orderBasicInfo == null) {
                    throw new TutorHeroesException("订单不存在");
                } else if (!orderBasicInfo.getCustomerId().equals(AuthUserContext.get().getId())) {
                    throw new TutorHeroesException("订单异常！");
                }

                BigDecimal price = new BigDecimal(orderBasicInfo.getPrice());
                BigDecimal serviceFee = new BigDecimal(orderBasicInfo.getServiceFee());
                BigDecimal discountAmount = new BigDecimal(orderBasicInfo.getDiscountAmount());
                BigDecimal priceToPay = price.add(serviceFee).subtract(discountAmount);

                _checkWalletAccount(priceToPay);
                // 1. 修改钱包余额
                if (!_updateBalance(priceToPay, AuthUserContext.get().getId(), BalanceOperationEnum.SUBTRACT)) {
                    // TODO 报警
                    throw new RuntimeException("更新余额失败");
                }
                // 2. 新增账单记录
                _newWalletPayment(orderId, priceToPay, PaymentTypeEnum.NEW_ORDER, AuthUserContext.get().getId());
                // 3. 修改订单状态
                orderFeignClient.orderPaid(orderId);
                // 4. 如果使用了券，把券消费掉
                if (new BigDecimal(orderBasicInfo.getDiscountAmount()).compareTo(BigDecimal.ZERO) != 0) {
                    couponService.useCoupon(orderId);
                }

                // 5.发送通知给 tutor
                EmailDTO emailDTO = new EmailDTO();
                emailDTO.setContent(String.format("%s-%s-%s-%s", orderBasicInfo.getCustomerId(), orderBasicInfo.getTutorId(), orderId, orderBasicInfo.getPrice()));
                emailFeignClient.sendOrderPaidEmail(emailDTO);

                return "OK";
            } finally {
                lock.unlock();
            }
        } else {
            throw new TutorHeroesException("付款的人太多啦，请再试一下～");
        }

    }

    private void _checkWalletAccount(BigDecimal priceToPay) throws TutorHeroesException {
        WalletAccount walletAccount = walletAccountAccess.retrieveWalletAccount(AuthUserContext.get().getId());
        if (walletAccount == null) {
            throw new TutorHeroesException("钱包账户异常！");
        } else if (walletAccount.getBalance().compareTo(priceToPay) < 0) {
            throw new TutorHeroesException("余额不足！");
        }
    }

    @SneakyThrows
    @Transactional(rollbackFor = Exception.class)
    @GlobalTransactional
    public String balancePayDemand(Long demandId) {
        if (lock.tryLock(500, TimeUnit.MILLISECONDS)) {
            try {
                Demand demand = demandFeignClient.getDemand(demandId).getData();
                if (!Objects.equals(demand.getStatus(), DemandStatusEnum.WAIT_PAY.getValue())) {
                    throw new TutorHeroesException("需求状态异常！");
                }

                _checkWalletAccount(MagicValue.MORE_DEMAND_PRICE);

                // 1. 修改钱包余额
                if (!_updateBalance(MagicValue.MORE_DEMAND_PRICE, AuthUserContext.get().getId(), BalanceOperationEnum.SUBTRACT)) {
                    // TODO 报警
                    throw new RuntimeException("更新余额失败");
                }

                // 2. 插入 Payment 表
                _newWalletPayment(demandId, MagicValue.MORE_DEMAND_PRICE, PaymentTypeEnum.NEW_DEMAND, demand.getUserId());

                // 3. 修改 demand 状态
                demandFeignClient.updateDemandPaid(demand.getId());
                return "OK";
            } finally {
                lock.unlock();
            }
        } else {
            throw new TutorHeroesException("付款的人太多啦，请再试一下～");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @SneakyThrows
    public void addTutorIncomeToWalletCoolingOff(Long orderId, BigDecimal amount, Long userId) {
        if (lock.tryLock(1000, TimeUnit.MILLISECONDS)) {
            try {
                // 查找有没有相关的支付记录
                List<Payment> payments = paymentAccess.retrievePayment(orderId, PaymentTypeEnum.BILL_TO_WALLET);
                if (payments.size() > 0) {
                    for (Payment payment : payments) {
                        if (payment.getTotalAmount().compareTo(amount) == 0) {
                            throw new TutorHeroesException("已经支付过了");
                        }
                    }
                }

                if (!_updateCoolingOffWallet(amount, userId, BalanceOperationEnum.ADD)) {
                    throw new RuntimeException("更新余额失败");
                }

                Payment payment = _newWalletPayment(orderId, amount, PaymentTypeEnum.BILL_TO_WALLET, userId);

                // 14 天以后再转到余额
                RedisUtil.addZSet(TaskEnum.AFTER_COOLING.getKey(), payment.toString(), TimeUtils.now() + 14 * 24 * 60 * 60);
            } finally {
                lock.unlock();
            }

        } else {
            throw new TutorHeroesException("付款的人太多啦，请再试一下～");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @SneakyThrows
    public void addBalanceAfterCooling(Long paymentId) {
        if (lock.tryLock(1000, TimeUnit.MILLISECONDS)) {
            try {
                // 查找有没有相关的支付记录
                Payment payment = paymentAccess.retrieveById(paymentId);

                if (payment.getReceiptAmount().compareTo(BigDecimal.ZERO) > 0) {
                    throw new TutorHeroesException("已经支付过了");
                }

                if (!_updateCoolingOffWallet(payment.getTotalAmount(), payment.getUserId(), BalanceOperationEnum.SUBTRACT)) {
                    throw new RuntimeException("更新冷静期余额失败");
                }

                if (!_updateBalance(payment.getTotalAmount(), payment.getUserId(), BalanceOperationEnum.ADD)) {
                    throw new RuntimeException("更新余额失败");
                }

                payment.setReceiptAmount(payment.getTotalAmount());
                paymentAccess.updatePayment(payment);
            } finally {
                lock.unlock();
            }

        } else {
            throw new TutorHeroesException("付款的人太多啦，请再试一下～");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @SneakyThrows
    public String withdrawBalance(BigDecimal amount, Long userId) {

        if (lock.tryLock(500, TimeUnit.MILLISECONDS)) {
            try {
                _checkBalanceEnough(amount, userId);

                if (!_updateBalance(amount, userId, BalanceOperationEnum.SUBTRACT)) {
                    // TODO 报警
                    throw new RuntimeException("更新余额失败");
                }

                _newWalletPayment(null, amount, PaymentTypeEnum.WITHDRAW, userId);
            } finally {
                lock.unlock();
            }
        } else {
            throw new TutorHeroesException("提现的人太多啦，请再试一下～");
        }

        return "OK";
    }

    @Transactional(rollbackFor = Exception.class)
    @SneakyThrows
    public void spendOnOrder(Long orderId, BigDecimal amount, Long userId) {
        if (lock.tryLock(500, TimeUnit.MILLISECONDS)) {
            try {
                _checkBalanceEnough(amount, userId);

                if (!_updateBalance(amount, userId, BalanceOperationEnum.SUBTRACT)) {
                    // TODO 报警
                    throw new RuntimeException("更新余额失败");
                }
                _newWalletPayment(orderId, amount, PaymentTypeEnum.NEW_ORDER, userId);
            } finally {
                lock.unlock();
            }
        } else {
            throw new TutorHeroesException("付款的人太多啦，请再试一下～");
        }
    }

    @SneakyThrows
    public void addOrderRefund(Long orderId, BigDecimal amount, Long userId) {
        if (lock.tryLock(500, TimeUnit.MILLISECONDS)) {
            try {
                List<Payment> payments = paymentAccess.retrievePayment(orderId, PaymentTypeEnum.REFUND_TO_WALLET);
                if (payments.size() > 0) {
                    throw new TutorHeroesException("已经退款过了");
                }

                if (!_updateBalance(amount, userId, BalanceOperationEnum.ADD)) {
                    // TODO 报警
                    throw new RuntimeException("更新余额失败");
                }
                Payment payment = new Payment();
                payment.setOrderId(orderId);
                payment.setTotalAmount(amount);
                payment.setUserId(userId);
                payment.setPaymentType(PaymentTypeEnum.REFUND_TO_WALLET.getValue());
                paymentAccess.create(payment);
            } finally {
                lock.unlock();
            }
        } else {
            throw new TutorHeroesException("退款的人太多啦，请晚点再试一下～");
        }
    }

    public WalletAccountVO getBalance(Long userId) {
        WalletAccount walletAccount = walletAccountAccess.retrieveWalletAccount(userId);
        if (walletAccount == null) {
            throw new TutorHeroesException("用户账户异常！");
        }
        return BeanUtil.copyProperties(walletAccount, WalletAccountVO.class);
    }

    private Boolean _updateCoolingOffWallet(BigDecimal amount, Long userId, BalanceOperationEnum operation) {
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
        return walletAccountAccess.updateWalletAccount(walletAccount);
    }

    private Boolean _updateBalance(BigDecimal amount, Long userId, BalanceOperationEnum operation) {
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
        return walletAccountAccess.updateWalletAccount(walletAccount);
    }

    public void addTopUp(BigDecimal amount, Long userId) {
        if (!_updateBalance(amount, userId, BalanceOperationEnum.ADD)) {
            // TODO 报警
            throw new RuntimeException("更新余额失败");
        }
    }

    private Payment _newWalletPayment(Long orderId, BigDecimal priceToPay, PaymentTypeEnum paymentTypeEnum, Long userId) {
        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setTotalAmount(priceToPay);
        payment.setUserId(userId);
        payment.setPaymentType(paymentTypeEnum.getValue());
        payment.setPaymentMethod(PaymentMethodEnum.WALLET_PAY.getValue());
        paymentAccess.create(payment);
        return payment;
    }

    private void _checkBalanceEnough(BigDecimal amount, Long userId) {
        WalletAccount walletAccount = walletAccountAccess.retrieveWalletAccount(userId);
        if (walletAccount == null) {
            throw new TutorHeroesException("用户账户异常！");
        } else if (walletAccount.getBalance().compareTo(amount) < 0) {
            throw new TutorHeroesException("余额不足！");
        }
    }
}
