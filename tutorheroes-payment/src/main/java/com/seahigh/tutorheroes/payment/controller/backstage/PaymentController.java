package com.seahigh.tutorheroes.payment.controller.backstage;

import com.alipay.api.response.AlipayTradeQueryResponse;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.payment.DTO.PaymentQueryDTO;
import com.seahigh.tutorheroes.payment.VO.PaymentVO;
import com.seahigh.tutorheroes.payment.model.wallet.TopUpOrder;
import com.seahigh.tutorheroes.payment.service.payment.AlipayService;
import com.seahigh.tutorheroes.payment.service.payment.PaymentService;
import com.seahigh.tutorheroes.payment.service.payment.WxpayService;
import com.seahigh.tutorheroes.payment.util.PaymentUtil;
import com.seahigh.tutorheroes.remote.payment.constant.PaymentMethodEnum;
import com.wechat.pay.java.service.payments.model.Transaction;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.math.BigDecimal;

/**
 * @author wangyonggang
 * @date 2023/6/28
 * @description
 */
@RestController("BackstagePaymentController")
@RequestMapping("/backstage")
public class PaymentController {
    @Resource
    private PaymentService paymentService;
    @Resource
    private AlipayService alipayService;
    @Resource
    private WxpayService wxpayService;
    @Resource
    private PaymentUtil paymentUtil;

    @PutMapping("/confirm-withdraw-paid")
    public ServerResponseEntity<String> confirmWithdrawPaid(@RequestParam Long paymentId) {
        paymentService.confirmWithdrawPaid(paymentId);
        return ServerResponseEntity.success("OK");
    }

    @GetMapping("/payment-page")
    public ServerResponseEntity<PageVO<PaymentVO>> getPaymentPage(@Valid PageDTO pageDTO, PaymentQueryDTO paymentQueryDTO) {
        return ServerResponseEntity.success(paymentService.getBillList(pageDTO, paymentQueryDTO));
    }

    @GetMapping("/query-order")
    public ServerResponseEntity<Boolean> queryOrder(@RequestParam Long orderId) {
        AlipayTradeQueryResponse alipayTradeQueryResponse = alipayService.queryOrder(String.valueOf(orderId));
        String msg = "";
        if (!alipayTradeQueryResponse.isSuccess()) {
            msg = "支付宝查询订单失败; ";
        } else {
            String tradeStatus = alipayTradeQueryResponse.getTradeStatus();
            if ("TRADE_SUCCESS".equals(tradeStatus)) {
                return ServerResponseEntity.success(true);
            }
        }

        Transaction transaction = wxpayService.queryOrder(String.valueOf(orderId));
        if (transaction == null) {
            msg += "微信查询订单失败，订单不存在";
            throw new TutorHeroesException(msg);
        } else {
            return ServerResponseEntity.success(Transaction.TradeStateEnum.SUCCESS.equals(transaction.getTradeState()));
        }
    }

    @PostMapping("/top-up")
    public ServerResponseEntity<String> topUpBalance(@RequestParam Long userId, @RequestParam BigDecimal amount) {
        TopUpOrder topUpOrder = new TopUpOrder();
        topUpOrder.setUserId(userId);
        topUpOrder.setAmount(amount);
        paymentUtil.newTopUpPayment(topUpOrder, null, PaymentMethodEnum.PLATFORM);
        return ServerResponseEntity.success("OK");
    }
}
