package com.seahigh.tutorheroes.payment.service.payment;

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
import com.seahigh.tutorheroes.payment.access.payment.AlipayAccess;
import com.seahigh.tutorheroes.payment.access.wallet.TopUpOrderAccess;
import com.seahigh.tutorheroes.payment.config.AlipayClientConfig;
import com.seahigh.tutorheroes.payment.constant.wallet.MagicValue;
import com.seahigh.tutorheroes.payment.constant.wallet.TopUpOrderStatusEnum;
import com.seahigh.tutorheroes.payment.model.payment.AlipayPayment;
import com.seahigh.tutorheroes.payment.model.wallet.TopUpOrder;
import com.seahigh.tutorheroes.payment.task.TaskEnum;
import com.seahigh.tutorheroes.payment.util.PaymentUtil;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.constant.DemandStatusEnum;
import com.seahigh.tutorheroes.remote.order.constant.OrderStatusEnum;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentMethodEnum;
import com.seahigh.tutorheroes.remote.order.feign.DemandFeignClient;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import com.seahigh.tutorheroes.remote.order.model.Demand;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.feign.ServiceGoodsFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.ParseException;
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
    private AlipayAccess alipayAccess;
    @Resource
    private PaymentUtil paymentUtil;
    @Resource
    private TopUpOrderAccess topUpOrderAccess;
    @Resource
    private DemandFeignClient demandFeignClient;

    private final ReentrantLock lock = new ReentrantLock();

    public String tradePagePay(Long orderId, Boolean balanceFirst) {
        log.info("AlipayService#tradePagePay orderId: {}", orderId);
        // 拿到订单信息
        OrderBasicInfoVO orderBasicInfo = orderFeignClient.getOrderBasicInfo(orderId).getData();
        log.info("AlipayService#tradePagePay orderBasicInfo: {}", JSONObject.toJSONString(orderBasicInfo));
        if (orderBasicInfo == null) {
            throw new TutorHeroesException("订单不存在");
        } else if (!orderBasicInfo.getCustomerId().equals(AuthUserContext.get().getId())) {
            throw new TutorHeroesException("订单异常！");
        }
        BigDecimal priceToPay = paymentUtil.getFinalPriceToPay(orderBasicInfo, balanceFirst);
        // 拿到商品信息中的商品标题
        Long serviceGoodsId = orderBasicInfo.getServiceGoodsId();
        ServiceGoodsBasicInfoVO serviceBasicInfo = serviceGoodsFeignClient.getServiceBasicInfo(serviceGoodsId, false, false, false).getData();
        log.info("AlipayService#tradePagePay serviceBasicInfo: {}", JSONObject.toJSONString(serviceBasicInfo));
        if (serviceBasicInfo == null) {
            throw new TutorHeroesException("商品不存在");
        }
        String serviceGoodsName = serviceBasicInfo.getTitle();

        return _alipayTradePagePay(orderId.toString(), priceToPay, serviceGoodsName);

    }

    public String topUpWallet(Long topUpOrderId) {
        log.info("AlipayService#topUpWallet topUpOrderId: {}", topUpOrderId);
        TopUpOrder topUpOrder = topUpOrderAccess.retrieveById(topUpOrderId);
        if (topUpOrder == null) {
            throw new TutorHeroesException("充值订单不存在");
        } else if (!TopUpOrderStatusEnum.WAIT_PAY.getValue().equals(topUpOrder.getStatus())) {
            throw new TutorHeroesException("订单状态异常");
        }

        return _alipayTradePagePay(MagicValue.TOP_UP_ORDER_PREFIX + topUpOrderId, topUpOrder.getAmount(), "TutorHero 钱包充值");
    }

    public String moreDemandPayment(Long demandId) {
        log.info("AlipayService#moreDemandPayment demandId: {}", demandId);
        return _alipayTradePagePay(MagicValue.ADD_DEMAND_ORDER_PREFIX + demandId, MagicValue.MORE_DEMAND_PRICE, "需求发布次数 x 1");
    }

    @Transactional(rollbackFor = Exception.class)
    @GlobalTransactional
    public String tradeNotify(Map<String, String> paramsMap) {
        String res = "failure";
        try {
            _checkAlipaySignature(paramsMap);
        } catch (TutorHeroesException e) {
            log.error("支付宝支付成功异步回调验签失败");
            return res;
        }

        // 1. 验证该通知数据中的 out_trade_no 是否为商家系统中创建的订单号
        Long orderId = Long.valueOf(paramsMap.get("out_trade_no"));
        OrderBasicInfoVO orderBasicInfo = orderFeignClient.getOrderBasicInfo(orderId).getData();
        if (orderBasicInfo == null) {
            log.error("支付宝支付回调验签失败, orderId: {} 不存在", orderId);
            return res;
        }

        // 2. 验证该通知数据中的 total_amount 是否确实为该订单的实际金额（即商户订单创建时的金额）
//        BigDecimal totalAmount = new BigDecimal(paramsMap.get("total_amount"));
//        BigDecimal orderPrice = new BigDecimal(orderBasicInfo.getPrice());
//        BigDecimal serviceFee = new BigDecimal(orderBasicInfo.getServiceFee());
//        BigDecimal finalPriceToPay = paymentUtil.getFinalPriceToPay(orderBasicInfo, false);
//        if (orderPrice.add(serviceFee).subtract().compareTo(totalAmount) != 0) {
//            log.error("支付宝支付成功异步回调验签失败, 回调传进来的: {}, 数据库里的是: {}", totalAmount, orderPrice.add(serviceFee));
//            return res;
//        }

        return _newPayment(orderBasicInfo, paramsMap);
    }

    @Transactional(rollbackFor = Exception.class)
    @GlobalTransactional
    public String topUpNotify(Map<String, String> paramsMap) {
        String res = "failure";
        try {
            _checkAlipaySignature(paramsMap);
        } catch (TutorHeroesException e) {
            log.error("支付宝支付成功异步回调验签失败");
            return res;
        }

        // 1. 验证该通知数据中的 out_trade_no 是否为商家系统中创建的订单号, 这里即为 TopUpOrderId
        String outTradeNo = paramsMap.get("out_trade_no");
        Long topUpOrderId = Long.valueOf(outTradeNo.replace(MagicValue.TOP_UP_ORDER_PREFIX, ""));

        TopUpOrder topUpOrder = topUpOrderAccess.retrieveById(topUpOrderId);

        if (topUpOrder == null) {
            log.error("充值订单不存在");
            return res;
        }

        // 2. 验证该通知数据中的 total_amount 是否确实为该订单的实际金额（即商户订单创建时的金额）
        BigDecimal totalAmount = new BigDecimal(paramsMap.get("total_amount"));
        if (topUpOrder.getAmount().compareTo(totalAmount) != 0) {
            log.error("支付宝支付成功异步回调验签失败, total amount 回调传进来的: {}, 数据库里的是: {}", totalAmount, topUpOrder.getAmount());
            return res;
        }

        // 6. 处理成功的逻辑
        return _newTopUpPayment(topUpOrderId, paramsMap);
    }

    public String addDemandOrderNotify(Map<String, String> paramsMap) {
        String res = "failure";
        try {
            _checkAlipaySignature(paramsMap);
        } catch (TutorHeroesException e) {
            log.error("支付宝支付成功异步回调验签失败");
            return res;
        }

        // 1. 验证该通知数据中的 out_trade_no 是否为商家系统中创建的订单号, 这里即为 addDemandOrderId
        String outTradeNo = paramsMap.get("out_trade_no");
        Long demandId = Long.valueOf(outTradeNo.replace(MagicValue.ADD_DEMAND_ORDER_PREFIX, ""));

        Demand demand = demandFeignClient.getDemand(demandId).getData();

        if (demand == null) {
            throw new TutorHeroesException("支付订单不存在！");
        }

        // 2. 验证该通知数据中的 total_amount 是否确实为该订单的实际金额（即商户订单创建时的金额）
        BigDecimal totalAmount = new BigDecimal(paramsMap.get("total_amount"));
        if (MagicValue.MORE_DEMAND_PRICE.compareTo(totalAmount) != 0) {
            log.error("支付宝支付成功异步回调验签失败, total amount 回调传进来的: {}, 数据库里的是: {}", totalAmount, MagicValue.MORE_DEMAND_PRICE);
            return res;
        }

        // 6. 处理成功的逻辑
        return _newDemandPayment(demand, paramsMap);
    }

    @Transactional(rollbackFor = Exception.class)
    @GlobalTransactional
    @SneakyThrows
    public AlipayTradeQueryResponse queryOrder(String outTradeNo) {
        log.info("支付宝订单查询: {}", outTradeNo);
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", outTradeNo);
        bizContent.put("query_options", new String[] {"trade_settle_info", "fund_bill_list"});
        request.setBizContent(bizContent.toString());
        AlipayTradeQueryResponse response = alipayClient.certificateExecute(request);
        log.info("支付宝订单查询结果: {}", response.getBody());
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
                if (outTradeNo.startsWith(MagicValue.TOP_UP_ORDER_PREFIX)) {
                    Long topUpOrderId = Long.valueOf(outTradeNo.replace(MagicValue.TOP_UP_ORDER_PREFIX, ""));
                    _newTopUpPayment(topUpOrderId, hashMap);
                } else if (outTradeNo.startsWith(MagicValue.ADD_DEMAND_ORDER_PREFIX)) {
                    Long demandId = Long.valueOf(outTradeNo.replace(MagicValue.ADD_DEMAND_ORDER_PREFIX, ""));
                    Demand demand = demandFeignClient.getDemand(demandId).getData();
                    if (demand != null && demand.getStatus().equals(DemandStatusEnum.WAIT_PAY.getValue())) {
                        _newDemandPayment(demand, hashMap);
                    }
                } else {
                    Long orderId = Long.valueOf(outTradeNo);
                    OrderBasicInfoVO orderBasicInfo = orderFeignClient.getOrderBasicInfo(orderId).getData();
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
            RedisUtil.addZSet(TaskEnum.ALIPAY_CHECK.getKey(), "6-" + orderId, TimeUtils.now() + 10);

            return response.getBody();
        } catch (AlipayApiException e) {
            throw new TutorHeroesException("支付宝支付失败", e);
        }
    }

    private String _newTopUpPayment(Long topUpOrderId, Map<String, String> paramsMap) {
        String res = "failure";

        // 处理逻辑幂等，即使支付宝重复通知，也不会重复处理
        // 同时加锁, 处理并发的问题
        if (lock.tryLock()) {
            try {
                log.info("AlipayService#_newTopUpPayment: topUpOrderId: {}, paramsMap: {}", topUpOrderId, paramsMap);

                TopUpOrder topUpOrder = topUpOrderAccess.retrieveById(topUpOrderId);
                if (topUpOrder == null) {
                    log.info("充值订单不存在, topUpOrderId: {}", topUpOrderId);
                    return res;
                } else if (!TopUpOrderStatusEnum.WAIT_PAY.getValue().equals(topUpOrder.getStatus())) {
                    log.info("充值订单状态异常, topUpOrderId: {}", topUpOrderId);
                    return res;
                }

                // 1. 插入 AlipayPayment 表
                AlipayPayment alipayPayment = _insertAlipayPayment(topUpOrderId, paramsMap);

                // 2. 插入 payment 表
                paymentUtil.newTopUpPayment(topUpOrder, alipayPayment.getId(), PaymentMethodEnum.ALIPAY);

                // 3. 删除 redis 记录
                RedisUtil.removeZSet(TaskEnum.TOP_UP_CHECK.getKey(), String.valueOf(topUpOrder.getId()));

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

                log.info("AlipayService#_newPayment: orderBasicInfo: {}, paramsMap: {}", orderBasicInfoVO, paramsMap);
                if (Objects.equals(orderBasicInfoVO.getStatus(), OrderStatusEnum.IN_PROGRESS.getValue())) {
                    return res;
                }

                Long orderId = Long.valueOf(orderBasicInfoVO.getId());
                // 1. 插入 AlipayPayment 表
                AlipayPayment alipayPayment = _insertAlipayPayment(orderId, paramsMap);

                // 2, 插入 payment 账单 表
                paymentUtil.newOrderPayment(orderBasicInfoVO, PaymentMethodEnum.ALIPAY, alipayPayment.getId(), alipayPayment.getTotalAmount(), alipayPayment.getReceiptAmount(), alipayPayment.getInvoiceAmount());

                // 5.删除定时任务
                RedisUtil.removeZSet(TaskEnum.ALIPAY_CHECK.getKey(), "*-" + orderId);

                res = "success";
            } finally {
                // 释放锁
                lock.unlock();
            }
        }
        return res;
    }

    private String _newDemandPayment(Demand demand, Map<String, String> paramsMap) {
        String res = "failure";
        if (lock.tryLock()) {
            try {
                log.info("AlipayService#_newDemandPayment: demand: {}, paramsMap: {}", demand, paramsMap);
                // 1. 插入 AlipayPayment 表
                AlipayPayment alipayPayment = _insertAlipayPayment(demand.getId(), paramsMap);
                // 2, 插入 payment 账单 表
                paymentUtil.newDemandPayment(demand, alipayPayment.getId(), PaymentMethodEnum.ALIPAY);
                res = "success";
            } finally {
                lock.unlock();
            }
        }
        return res;
    }

    @SneakyThrows
    private AlipayPayment _insertAlipayPayment(Long orderId, Map<String, String> paramsMap) {
        AlipayPayment alipayPayment = new AlipayPayment();
        alipayPayment.setOutTradeNo(String.valueOf(orderId));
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
        try {
            alipayPayment.setGmtPayment(TimeUtils.strToTs(paramsMap.get("gmt_payment"), "EEE MMM dd HH:mm:ss zzz yyyy", java.util.Locale.US));
        } catch (ParseException e) {
            alipayPayment.setGmtPayment(TimeUtils.strToTs(paramsMap.get("gmt_payment"), "", null));
        }
        alipayPayment.setFundBillList(paramsMap.get("fund_bill_list"));
        log.info("插入 alipayPayment: {}", alipayPayment);
        alipayAccess.createNewPayment(alipayPayment);
        return alipayPayment;
    }

    private void _checkAlipaySignature(Map<String, String> paramsMap) throws TutorHeroesException {
        // 验签
        boolean signVerified; //调用SDK验证签名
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

        // 3. 验证该通知数据中的 seller_id（或者seller_email) 是否为out_trade_no这笔单据的对应的操作方
        String sellerId = paramsMap.get("seller_id");
        String sellerIdExpected = alipayClientConfig.getSELLER_ID();
        if (!Objects.equals(sellerId, sellerIdExpected)) {
            log.error("支付宝支付成功异步回调验签失败, sellerId 传进来的: {}, 应该是: {}", sellerId, sellerIdExpected);
            throw new TutorHeroesException("支付宝支付成功异步回调验签失败");
        }
        // 4. 验证该通知数据中的 app_id 是否为该商户本身
        String appId = paramsMap.get("app_id");
        String appIdExpected = alipayClientConfig.getAPPID();
        if (!Objects.equals(appId, appIdExpected)) {
            log.error("支付宝支付成功异步回调验签失败, appId 传进来的: {}, 应该是: {}", appId, appIdExpected);
            throw new TutorHeroesException("支付宝支付成功异步回调验签失败");
        }
        // 5. 判断 Trade success
        String tradeStatus = paramsMap.get("trade_status");
        if (!"TRADE_SUCCESS".equals(tradeStatus)) {
            log.error("支付未成功");
            throw new TutorHeroesException("支付失败");
        }

    }
}
