package com.seahigh.tutorheroes.payment.controller.web.payment;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.payment.service.payment.WxpayService;
import com.wechat.pay.java.service.payments.model.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * @author wangyonggang
 * @date 2023/6/8
 * @description
 */
@RestController
@RequestMapping("/wxpay")
@Slf4j
public class WxpayController {
    @Resource
    private WxpayService wxpayService;

    @GetMapping("/pay-url")
    public ServerResponseEntity<String> getPayUrl(@RequestParam Long orderId, @RequestParam Boolean balanceFirst) {
        return ServerResponseEntity.success(wxpayService.getPayUrl(orderId, balanceFirst));
    }

    @GetMapping("/top-up")
    public ServerResponseEntity<String> topUp(@RequestParam Long topUpOrderId) {
        return ServerResponseEntity.success(wxpayService.topUpWallet(topUpOrderId));
    }

    @GetMapping(value="/add-demand")
    public ServerResponseEntity<String> moreDemand(@RequestParam Long demandId) {
        return ServerResponseEntity.success(wxpayService.moreDemandPayment(demandId));
    }

    @PostMapping(value="/ua/notify")
    public String tradeNotify(HttpServletRequest request) {
        return wxpayService.tradeNotify(request);
    }

    @GetMapping("/queryOrder")
    public ServerResponseEntity<Transaction> queryOrder(@RequestParam Long orderId) {
        return ServerResponseEntity.success(wxpayService.queryOrder(String.valueOf(orderId)));
    }
}
