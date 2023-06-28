package com.seahigh.tutorheroes.payment.service;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.seahigh.tutorheroes.common.cache.util.RedisUtil;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.payment.access.AlipayAccess;
import com.seahigh.tutorheroes.payment.access.PaymentAccess;
import com.seahigh.tutorheroes.payment.config.AlipayClientConfig;
import com.seahigh.tutorheroes.payment.model.AlipayPayment;
import com.seahigh.tutorheroes.payment.task.TaskEnum;
import com.seahigh.tutorheroes.payment.util.PaymentUtil;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentTypeEnum;
import com.seahigh.tutorheroes.remote.payment.model.Payment;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.feign.ServiceGoodsFeignClient;
import com.seahigh.tutorheroes.remote.wallet.feign.WalletFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;

@Service
@Slf4j
public class AlipayService {
    @Resource
    private AlipayClient alipayClient;
    @Resource
    private AlipayClientConfig alipayClientConfig;
    @Resource
    private OrderFeignClient orderFeignClient;
    @Resource
    private ServiceGoodsFeignClient serviceGoodsFeignClient;
    @Resource
    private WalletFeignClient walletFeignClient;
    @Resource
    private AlipayAccess alipayAccess;
    @Resource
    private PaymentUtil paymentUtil;
    @Resource
    private PaymentAccess paymentAccess;

    private final ReentrantLock lock = new ReentrantLock();

    public String tradePagePay(Long orderId, Boolean balanceFirst) {
        // 拿到订单信息
        OrderBasicInfoVO orderBasicInfo = orderFeignClient.getOrderBasicInfo(orderId);
        if (orderBasicInfo == null) {
            // TODO 报警
            throw new TutorHeroesException("订单不存在");
        } else if (!orderBasicInfo.getCustomerId().equals(AuthUserContext.get().getId())) {
            throw new TutorHeroesException("订单异常！");
        }
        BigDecimal priceToPay = paymentUtil.getFinalPriceToPay(orderBasicInfo, balanceFirst);
        // 拿到商品信息中的商品标题
        Long serviceGoodsId = orderBasicInfo.getServiceGoodsId();
        ServiceGoodsBasicInfoVO serviceBasicInfo = serviceGoodsFeignClient.getServiceBasicInfo(serviceGoodsId, false, false, false);
        if (serviceBasicInfo == null) {
            throw new TutorHeroesException("商品不存在");
        }
        String serviceGoodsName = serviceBasicInfo.getTitle();

        return _alipayTradePagePay(orderId.toString(), priceToPay, serviceGoodsName);

    }

    @Transactional(rollbackFor = Exception.class)
    @GlobalTransactional
    public String tradeNotify(Map<String, String> paramsMap) {
        String res = "failure";
        // 验签
        // 3. 验证该通知数据中的 seller_id（或者seller_email) 是否为out_trade_no这笔单据的对应的操作方
        // 4. 验证该通知数据中的 app_id 是否为该商户本身
        // 5. 判断 Trade success
        try {
            _checkAlipaySignature(paramsMap);
        } catch (TutorHeroesException e) {
            log.error("支付宝支付成功异步回调验签失败");
            return res;
        }

        // 1. 验证该通知数据中的 out_trade_no 是否为商家系统中创建的订单号
        Long orderId = Long.valueOf(paramsMap.get("out_trade_no"));
        OrderBasicInfoVO orderBasicInfo = orderFeignClient.getOrderBasicInfo(orderId);
        if (orderBasicInfo == null) {
            log.error("支付宝支付回调验签失败, orderId: {} 不存在", orderId);
            return res;
        }

        // 2. 验证该通知数据中的 total_amount 是否确实为该订单的实际金额（即商户订单创建时的金额）
        BigDecimal totalAmount = new BigDecimal(paramsMap.get("total_amount"));
        BigDecimal orderPrice = new BigDecimal(orderBasicInfo.getPrice());
        BigDecimal serviceFee = new BigDecimal(orderBasicInfo.getServiceFee());
        if (orderPrice.add(serviceFee).compareTo(totalAmount) != 0) {
            log.error("支付宝支付成功异步回调验签失败, 回调传进来的: {}, 数据库里的是: {}", totalAmount, orderPrice.add(serviceFee));
            return res;
        }

        return _newPayment(orderBasicInfo, paramsMap);
    }

    @Transactional(rollbackFor = Exception.class)
    @GlobalTransactional
    public String topUpNotify(Map<String, String> paramsMap) {
        String res = "failure";
        // 验签
        // 3. 验证该通知数据中的 seller_id（或者seller_email) 是否为out_trade_no这笔单据的对应的操作方
        // 4. 验证该通知数据中的 app_id 是否为该商户本身
        // 5. 判断 Trade success
        try {
            _checkAlipaySignature(paramsMap);
        } catch (TutorHeroesException e) {
            log.error("支付宝支付成功异步回调验签失败");
            return res;
        }

        // 1. 验证该通知数据中的 out_trade_no 是否为商家系统中创建的订单号, 这里即为 TopUpPaymentId
        Long topUpPaymentId = Long.valueOf(paramsMap.get("out_trade_no").replace("top_", ""));
        Payment payment = paymentAccess.retrieveById(topUpPaymentId);
        if (payment == null) {
            log.error("支付宝支付回调验签失败, topUpPaymentId: {} 不存在", topUpPaymentId);
            return res;
        }

        // 2. 验证该通知数据中的 total_amount 是否确实为该订单的实际金额（即商户订单创建时的金额）
        BigDecimal totalAmount = new BigDecimal(paramsMap.get("total_amount"));
        BigDecimal receiptAmount = new BigDecimal(paramsMap.get("receipt_amount"));
        if (payment.getTotalAmount().compareTo(totalAmount) != 0) {
            log.error("支付宝支付成功异步回调验签失败, total amount 回调传进来的: {}, 数据库里的是: {}", totalAmount, payment.getTotalAmount());
            return res;
        } else if (payment.getReceiptAmount().compareTo(receiptAmount) != 0) {
            log.error("支付宝支付成功异步回调验签失败, receipt amount 回调传进来的: {}, 数据库里的是: {}", receiptAmount, payment.getReceiptAmount());
            return res;
        }

        // 6. 处理成功的逻辑
        return _newTopUpPayment(payment, paramsMap);
    }

    @Transactional(rollbackFor = Exception.class)
    @GlobalTransactional
    @SneakyThrows
    public AlipayTradeQueryResponse queryOrder(String outTradeNo) {
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", outTradeNo);
        bizContent.put("query_options", new String[] {"trade_settle_info", "fund_bill_list"});
        request.setBizContent(bizContent.toString());
        AlipayTradeQueryResponse response = alipayClient.certificateExecute(request);
        if (response.isSuccess()) {
            String tradeStatus = response.getTradeStatus();
            if ("TRADE_SUCCESS".equals(tradeStatus)) {
                Map<String, String> hashMap = new HashMap<>();
                hashMap.put("total_amount", response.getTotalAmount());
                hashMap.put("receipt_amount", response.getReceiptAmount());
                hashMap.put("invoice_amount", response.getInvoiceAmount());
                hashMap.put("buyer_pay_amount", response.getBuyerPayAmount());
                hashMap.put("fund_bill_list", response.getFundBillList().toString());
                hashMap.put("gmt_payment", response.getSendPayDate().toString());
                hashMap.put("trade_no", response.getTradeNo());
                hashMap.put("buyer_user_id", response.getBuyerUserId());
                if (outTradeNo.startsWith("top_")) {
                    Long paymentId = Long.valueOf(outTradeNo.replace("top_", ""));
                    Payment payment = paymentAccess.retrieveById(paymentId);
                    if (payment.getPaymentId() == null) {
                        _newTopUpPayment(payment, hashMap);
                    }
                } else {
                    Long orderId = Long.valueOf(outTradeNo);
                    OrderBasicInfoVO orderBasicInfo = orderFeignClient.getOrderBasicInfo(orderId);
                    if (OrderStatusEnum.PENDING_PAYMENT.getValue().equals(orderBasicInfo.getStatus())) {
                        _newPayment(orderBasicInfo, hashMap);
                    }

                }
            } else if ("WAIT_BUYER_PAY".equals(tradeStatus)) {
                // TODO
            } else if ("TRADE_CLOSED".equals(tradeStatus)) {
                // TODO
            } else if ("TRADE_FINISHED".equals(tradeStatus)) {
                // TODO
            }
        } else {
            log.error("checkPaymentStatus 失败, orderId: {} 还未创建", outTradeNo);
            // TODO 报警 查单失败
        }
        return response;
    }

    public String topUpWallet(Long popUpPaymentId) {
        Payment payment = paymentAccess.retrieveById(popUpPaymentId);
        return _alipayTradePagePay("top_" + payment.getId(), payment.getTotalAmount(), "TutorHero 钱包充值");
    }

    private String _alipayTradePagePay(String orderId, BigDecimal priceToPay, String subject) {
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        //异步接收地址，仅支持http/https，公网可访问
        request.setNotifyUrl(alipayClientConfig.getNotify_url());
        //同步跳转地址，仅支持http/https
        request.setReturnUrl("http://localhost:5173/home");

        // 传参
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", orderId);
        bizContent.put("product_code", "FAST_INSTANT_TRADE_PAY");
        bizContent.put("total_amount", priceToPay.toString());
        bizContent.put("subject", subject);
        bizContent.put("qr_pay_mode", "4");
        bizContent.put("qrcode_width", "250");
        log.info(bizContent.toString());
        // 订单绝对超时时间, 格式为yyyy-MM-dd HH:mm:ss
        // bizContent.put("time_expire", "");
        request.setBizContent(bizContent.toString());

        request.setBizContent(bizContent.toString());
        try {
            AlipayTradePagePayResponse response = alipayClient.pageExecute(request);
            if(response.isSuccess()){
                log.info("调用成功, {}", response.getBody());
            } else {
                log.info("调用失败, {}", response.getBody());
                throw new TutorHeroesException("支付宝支付失败", response.getBody());
            }
            // 开启定时任务，监听 支付宝支付状态，避免因为 alipay 的回调失败, value 为 5-订单号，5 表示重试次数
            RedisUtil.addZSet(TaskEnum.ALIPAY_CHECK.getKey(), "6-" + orderId.toString(), TimeUtils.now() + 10);

            return response.getBody();
        } catch (AlipayApiException e) {
            throw new TutorHeroesException("支付宝支付失败", e);
        }
    }

    private String _newTopUpPayment(Payment payment, Map<String, String> paramsMap) {
        String res = "failure";

        // 处理逻辑幂等，即使支付宝重复通知，也不会重复处理
        // 同时加锁, 处理并发的问题
        if (lock.tryLock()) {
            try {
                if (payment.getPaymentId() != null) {
                    return res;
                }

                // 1. 插入 AlipayPayment 表
                AlipayPayment alipayPayment = _insertAlipayPayment(payment.getId(), paramsMap);

                payment.setPaymentId(alipayPayment.getId());
                paymentUtil.newTopUpPayment(payment);

            } finally {
                lock.unlock();
            }
        }

        return res;
    }

    private String _newPayment(OrderBasicInfoVO orderBasicInfoVO, Map<String, String> paramsMap) {
        String res = "failure";

        // 处理逻辑幂等，即使支付宝重复通知，也不会重复处理
        // 同时加锁, 处理并发的问题
        if (lock.tryLock()) {
            try {

                if (Objects.equals(orderBasicInfoVO.getStatus(), OrderStatusEnum.IN_PROGRESS.getValue())) {
                    return res;
                }

                Long orderId = Long.valueOf(orderBasicInfoVO.getId());
                // 1. 插入 AlipayPayment 表
                AlipayPayment alipayPayment = _insertAlipayPayment(orderId, paramsMap);

                // 2, 插入 payment 表
                paymentUtil.newOrderPayment(orderBasicInfoVO, PaymentTypeEnum.ALIPAY, alipayPayment.getId(), alipayPayment.getTotalAmount(), alipayPayment.getReceiptAmount(), alipayPayment.getInvoiceAmount());

                // 5.删除定时任务
                RedisUtil.removeZSet(TaskEnum.ALIPAY_CHECK.getKey(), "-" + orderId);

                res = "success";
            } finally {
                // 释放锁
                lock.unlock();
            }
        }
        return res;

    }

    @SneakyThrows
    private AlipayPayment _insertAlipayPayment(Long orderId, Map<String, String> paramsMap) {
        AlipayPayment alipayPayment = new AlipayPayment();
        alipayPayment.setOrderId(orderId);
        alipayPayment.setTradeNo(paramsMap.get("trade_no"));
        if (paramsMap.get("buyer_id") != null) {
            alipayPayment.setBuyerId(paramsMap.get("buyer_id"));
        } else if (paramsMap.get("buyer_user_id") != null) {
            // 这个 if 是针对手动查单的时候，返回参数名不一样
            alipayPayment.setBuyerId(paramsMap.get("buy_user_id"));
        }
        alipayPayment.setSellerId(paramsMap.get("seller_id"));
        alipayPayment.setTotalAmount(new BigDecimal(paramsMap.get("total_amount")));
        alipayPayment.setReceiptAmount(new BigDecimal(paramsMap.get("receipt_amount")));
        alipayPayment.setInvoiceAmount(new BigDecimal(paramsMap.get("invoice_amount")));
        alipayPayment.setBuyerPayAmount(new BigDecimal(paramsMap.get("buyer_pay_amount")));
        alipayPayment.setGmtPayment(TimeUtils.strToTs(paramsMap.get("gmt_payment"), "EEE MMM dd HH:mm:ss zzz yyyy", java.util.Locale.US));
        alipayPayment.setFundBillList(paramsMap.get("fund_bill_list"));
        alipayAccess.createNewPayment(alipayPayment);
        return alipayPayment;
    }

    private void _checkAlipaySignature(Map<String, String> paramsMap) throws TutorHeroesException {
        boolean signVerified = false; //调用SDK验证签名
        try {
            signVerified = AlipaySignature.rsaCertCheckV1(paramsMap, alipayClientConfig.getALIPAY_PUBLIC_KEY(), alipayClientConfig.getCHARSET(), alipayClientConfig.getSIGNTYPE());
        } catch (AlipayApiException e) {
            log.error("支付宝支付成功异步回调验签失败", e);
            throw new TutorHeroesException("支付宝支付成功异步回调验签失败");
        }
        if (!signVerified) {
            // TODO 验签失败则记录异常日志，并在response中返回failure.
            log.error("支付宝支付成功异步回调验签失败");
            throw new TutorHeroesException("支付宝支付成功异步回调验签失败");
        }

        String sellerId = paramsMap.get("seller_id");
        String sellerIdExpected = alipayClientConfig.getSELLER_ID();
        if (!Objects.equals(sellerId, sellerIdExpected)) {
            log.error("支付宝支付成功异步回调验签失败, sellerId 传进来的: {}, 应该是: {}", sellerId, sellerIdExpected);
            throw new TutorHeroesException("支付宝支付成功异步回调验签失败");
        }
        String appId = paramsMap.get("app_id");
        String appIdExpected = alipayClientConfig.getAPPID();
        if (!Objects.equals(appId, appIdExpected)) {
            log.error("支付宝支付成功异步回调验签失败, appId 传进来的: {}, 应该是: {}", appId, appIdExpected);
            throw new TutorHeroesException("支付宝支付成功异步回调验签失败");
        }
        String tradeStatus = paramsMap.get("trade_status");
        if (!"TRADE_SUCCESS".equals(tradeStatus)) {
            log.error("支付未成功");
            throw new TutorHeroesException("支付失败");
        }

    }
}
