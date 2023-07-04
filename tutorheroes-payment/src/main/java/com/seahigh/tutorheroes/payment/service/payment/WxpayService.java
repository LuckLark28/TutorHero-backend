package com.seahigh.tutorheroes.payment.service.payment;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.cloud.commons.io.IOUtils;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.payment.access.payment.WxPaymentAccess;
import com.seahigh.tutorheroes.payment.access.wallet.TopUpOrderAccess;
import com.seahigh.tutorheroes.payment.config.WxPayClientConfig;
import com.seahigh.tutorheroes.payment.constant.wallet.MagicValue;
import com.seahigh.tutorheroes.payment.constant.wallet.TopUpOrderStatusEnum;
import com.seahigh.tutorheroes.payment.model.payment.WxPayment;
import com.seahigh.tutorheroes.payment.model.wallet.TopUpOrder;
import com.seahigh.tutorheroes.payment.task.TaskEnum;
import com.seahigh.tutorheroes.payment.util.PaymentUtil;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.constant.DemandStatusEnum;
import com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum;
import com.seahigh.tutorheroes.remote.order.feign.DemandFeignClient;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import com.seahigh.tutorheroes.remote.order.model.Demand;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentMethodEnum;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.feign.ServiceGoodsFeignClient;
import com.wechat.pay.java.core.exception.ServiceException;
import com.wechat.pay.java.core.notification.NotificationConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.payments.nativepay.NativePayService;
import com.wechat.pay.java.service.payments.nativepay.model.*;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;

import com.wechat.pay.java.core.Config;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author wangyonggang
 * @date 2023/6/8
 * @description
 */
@Service
@Slf4j
public class WxpayService {
    @Resource
    private NativePayService wxpayClient;
    @Resource
    private WxPayClientConfig wxPayClientConfig;
    @Resource
    private OrderFeignClient orderFeignClient;
    @Resource
    private ServiceGoodsFeignClient serviceGoodsFeignClient;
    @Resource
    private Config config;
    @Resource
    private WxPaymentAccess wxPaymentAccess;
    @Resource
    private PaymentUtil paymentUtil;
    @Resource
    private TopUpOrderAccess topUpOrderAccess;
    @Resource
    private DemandFeignClient demandFeignClient;

    private final ReentrantLock lock = new ReentrantLock();

    public String getPayUrl(Long orderId, Boolean balanceFirst) {
        log.info("WxpayService#getPayUrl, orderId: {}, balanceFirst: {}", orderId, balanceFirst);
        OrderBasicInfoVO orderBasicInfo = orderFeignClient.getOrderBasicInfo(orderId).getData();
        if (orderBasicInfo == null) {
            throw new TutorHeroesException("订单不存在");
        }

        ServiceGoodsBasicInfoVO serviceBasicInfo = serviceGoodsFeignClient.getServiceBasicInfo(orderBasicInfo.getServiceGoodsId(), false, false, false).getData();
        log.info("serviceBasicInfo: {}", serviceBasicInfo);

        // request.setXxx(val)设置所需参数，具体参数可见Request定义
        BigDecimal finalPriceToPay = paymentUtil.getFinalPriceToPay(orderBasicInfo, balanceFirst);
        return _getWechatPayUrl(finalPriceToPay, String.valueOf(orderId), serviceBasicInfo.getTitle());
    }

    public String topUpWallet(Long topUpOrderId) {
        log.info("WxpayService#topUpWallet, topUpOrderId: {}", topUpOrderId);
        TopUpOrder topUpOrder = topUpOrderAccess.retrieveById(topUpOrderId);
        log.info("topUpOrder: {}", topUpOrder);
        if (topUpOrder == null) {
            throw new TutorHeroesException("充值订单不存在");
        } else if (!topUpOrder.getStatus().equals(TopUpOrderStatusEnum.WAIT_PAY.getValue())) {
            throw new TutorHeroesException("订单状态异常");
        }

        return _getWechatPayUrl(topUpOrder.getAmount(), MagicValue.TOP_UP_ORDER_PREFIX + topUpOrderId, "TutorHero 钱包充值");
    }

    public String moreDemandPayment(Long demandId) {
        log.info("WxpayService#moreDemandPayment, demandId: {}", demandId);
        Demand demand = demandFeignClient.getDemand(demandId).getData();
        log.info("demand: {}", demand);
        if (demand == null) {
            throw new TutorHeroesException("充值订单不存在");
        } else if (!demand.getStatus().equals(DemandStatusEnum.WAIT_PAY.getValue())) {
            throw new TutorHeroesException("订单状态异常");
        }

        return _getWechatPayUrl(MagicValue.MORE_DEMAND_PRICE, MagicValue.ADD_DEMAND_ORDER_PREFIX + demandId, "TutorHero 发布需求");
    }

    @Transactional(rollbackFor = Exception.class)
    @GlobalTransactional
    public Transaction queryOrder(String outTradeNo) {
        log.info("WxpayService#queryOrder, outTradeNo: {}", outTradeNo);
        QueryOrderByOutTradeNoRequest queryRequest = new QueryOrderByOutTradeNoRequest();
        queryRequest.setMchid(wxPayClientConfig.getMerchantId());
        queryRequest.setOutTradeNo(outTradeNo);

        try {
            Transaction transaction = wxpayClient.queryOrderByOutTradeNo(queryRequest);
            log.info("transaction: {}", transaction);
            if (Transaction.TradeStateEnum.SUCCESS.equals(transaction.getTradeState())) {
                if (outTradeNo.startsWith(MagicValue.TOP_UP_ORDER_PREFIX)) {
                    long topUpOrderId = Long.parseLong(outTradeNo.replace(MagicValue.TOP_UP_ORDER_PREFIX, ""));
                    _newTopUpPayment(topUpOrderId, transaction);
                } else if (outTradeNo.startsWith(MagicValue.ADD_DEMAND_ORDER_PREFIX)) {
                    long demandId = Long.parseLong(outTradeNo.replace(MagicValue.ADD_DEMAND_ORDER_PREFIX, ""));
                    _newDemandPayment(demandId, transaction);
                } else {
                    OrderBasicInfoVO orderBasicInfo = orderFeignClient.getOrderBasicInfo(Long.valueOf(transaction.getOutTradeNo())).getData();
                    _newPayment(orderBasicInfo, transaction);
                }
            }
            return transaction;
        } catch (ServiceException e) {
            // API返回失败, 例如ORDER_NOT_EXISTS
            throw new TutorHeroesException(e.getErrorCode(), e.getErrorMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @GlobalTransactional
    public String tradeNotify(HttpServletRequest request) {
        log.info("WxpayService#tradeNotify, request: {}", request);
        String wechatPayCertificateSerialNumber = request.getHeader("Wechatpay-Serial");
        String timestamp = request.getHeader("Wechatpay-Timestamp");
        String nonce = request.getHeader("Wechatpay-Nonce");
        String signature = request.getHeader("Wechatpay-Signature");
        request.getHeader("Wechatpay-Signature-Type");

        String requestBody = _readBody(request);

        // 构造 RequestParam
        RequestParam requestParam = new RequestParam.Builder()
                .serialNumber(wechatPayCertificateSerialNumber)
                .nonce(nonce)
                .signature(signature)
                .timestamp(timestamp)
                .body(requestBody)
                .build();

        // 初始化 NotificationParser
        NotificationParser parser = new NotificationParser((NotificationConfig) config);

        // 以支付通知回调为例，验签、解密并转换成 Transaction
        Transaction transaction = parser.parse(requestParam, Transaction.class);
        log.info("transaction: {}", transaction);
        if (transaction.getTradeState().equals(Transaction.TradeStateEnum.SUCCESS)) {
            String outTradeNo = transaction.getOutTradeNo();
            if (outTradeNo.startsWith(MagicValue.TOP_UP_ORDER_PREFIX)) {
                Long topUpPaymentId = Long.valueOf(outTradeNo.replace(MagicValue.TOP_UP_ORDER_PREFIX, ""));
                _newTopUpPayment(topUpPaymentId, transaction);
            } else if (outTradeNo.startsWith(MagicValue.ADD_DEMAND_ORDER_PREFIX)) {
                Long demandId = Long.valueOf(outTradeNo.replace(MagicValue.ADD_DEMAND_ORDER_PREFIX, ""));
                _newDemandPayment(demandId, transaction);
            } else {
                OrderBasicInfoVO orderBasicInfo = orderFeignClient.getOrderBasicInfo(Long.valueOf(outTradeNo)).getData();
                _newPayment(orderBasicInfo, transaction);
            }
        }
        return "Ok";
    }

    private String _readBody(HttpServletRequest request) {
        try {
            return IOUtils.toString(request.getInputStream(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void _newTopUpPayment(Long topUpOrderId, Transaction transaction) {
        if (lock.tryLock()) {
            try {
                TopUpOrder topUpOrder = topUpOrderAccess.retrieveById(topUpOrderId);
                if (topUpOrder == null) {
                    throw new TutorHeroesException("充值订单不存在");
                } else if (!topUpOrder.getStatus().equals(TopUpOrderStatusEnum.WAIT_PAY.getValue())) {
                    throw new TutorHeroesException("订单状态异常");
                }
                log.info("new top up payment: {}", transaction);
                // 1. 插入 WxPayment
                WxPayment wxPayment = _insertWxPayment(topUpOrderId, transaction);
                // 2. 修改 TopUpPayment 状态
                paymentUtil.newTopUpPayment(topUpOrder, wxPayment.getId(), PaymentMethodEnum.WECHAT_PAY);
            } finally {
                lock.unlock();
            }
        }
    }

    private void _newDemandPayment(Long demandId, Transaction transaction) {
        if (lock.tryLock()) {
            try {
                Demand demand = demandFeignClient.getDemand(demandId).getData();
                if (demand == null) {
                    throw new TutorHeroesException("充值订单不存在");
                } else if (!demand.getStatus().equals(DemandStatusEnum.WAIT_PAY.getValue())) {
                    throw new TutorHeroesException("订单状态异常");
                }
                log.info("new top up payment: {}", transaction);
                // 1. 插入 WxPayment
                WxPayment wxPayment = _insertWxPayment(demandId, transaction);
                // 2. 修改 TopUpPayment 状态
                paymentUtil.newDemandPayment(demand, wxPayment.getId(), PaymentMethodEnum.WECHAT_PAY);
            } finally {
                lock.unlock();
            }
        }
    }

    private void  _newPayment(OrderBasicInfoVO orderBasicInfo, Transaction transaction) {

        if (Objects.equals(orderBasicInfo.getStatus(), OrderStatusEnum.IN_PROGRESS.getValue())) {
            return;
        }

        if (lock.tryLock()) {
            try {
                log.info("new payment: {}", transaction);
                Long orderId = Long.valueOf(orderBasicInfo.getId());

                // 1. 插入 WxPayment
                WxPayment wxPayment = _insertWxPayment(orderId, transaction);

                paymentUtil.newOrderPayment(orderBasicInfo, PaymentMethodEnum.WECHAT_PAY, wxPayment.getId(), wxPayment.getTotal(), wxPayment.getPayerTotal(), null);

                // 4.删除定时任务
                RedisUtil.removeZSet(TaskEnum.WXPAY_CHECK.getKey(), "*-" + orderId);

            } finally {
                lock.unlock();
            }
        }
    }

    private WxPayment _insertWxPayment(Long orderId, Transaction transaction) {
        WxPayment wxPayment = new WxPayment();
        wxPayment.setOrderId(orderId);
        wxPayment.setTransactionId(transaction.getTransactionId());
        wxPayment.setBankType(transaction.getBankType());
        wxPayment.setOpenId(transaction.getPayer().getOpenid());
        wxPayment.setTotal(BigDecimal.valueOf(transaction.getAmount().getTotal()).divide(new BigDecimal(100), 2, RoundingMode.UNNECESSARY));
        wxPayment.setPayerTotal(BigDecimal.valueOf(transaction.getAmount().getPayerTotal()).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP));
        DateTime parse = DateUtil.parse(transaction.getSuccessTime());
        wxPayment.setSuccessTime(parse.getTime() / 1000);
        wxPaymentAccess.create(wxPayment);
        log.info("插入 wxPayment: {}", wxPayment);
        return wxPayment;
    }

    private String _getWechatPayUrl(BigDecimal finalPriceToPay, String orderId, String description) {
        PrepayRequest request = new PrepayRequest();
        Amount amount = new Amount();
        amount.setTotal(finalPriceToPay.multiply(new BigDecimal(100)).intValue()); // 单位是 分
        request.setAmount(amount);
        request.setAppid(wxPayClientConfig.getAppId());
        request.setMchid(wxPayClientConfig.getMerchantId());
        request.setNotifyUrl(wxPayClientConfig.getNotifyUrl());
        request.setOutTradeNo(orderId);
        request.setDescription(description);
        // 调用下单方法，得到应答
        try {
            PrepayResponse response = wxpayClient.prepay(request);
            // 开启定时任务，监听 支付状态，避免因为微信的回调失败, value 为 5-订单号，5 表示重试次数
            RedisUtil.addZSet(TaskEnum.WXPAY_CHECK.getKey(), "6-" + orderId, TimeUtils.now() + 10);

            // 使用微信扫描 code_url 对应的二维码，即可体验Native支付
            return response.getCodeUrl();
        } catch (Exception e) {
            throw new TutorHeroesException("订单异常");
        }
    }
}
