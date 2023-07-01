package com.seahigh.tutorheroes.payment.controller.web.payment;

import com.alipay.api.response.AlipayTradeQueryResponse;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.payment.constant.wallet.MagicValue;
import com.seahigh.tutorheroes.payment.service.payment.AlipayService;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @author wangyonggang
 * @date 2023/5/18
 * @description
 */
@RestController
@RequestMapping("/alipay")
@Slf4j
public class AlipayController {
    @Resource
    private AlipayService alipayService;

    @GetMapping(value="/tradePagePay")
    public ServerResponseEntity<String> tradePagePay(@RequestParam Long orderId, @RequestParam Boolean balanceFirst) {
        log.info("tradePagePay orderId: {}", orderId);
        // alipay 返回一个 form 表单的 html 字符串
        String formStr = alipayService.tradePagePay(orderId, balanceFirst);
        // 前端会提交这个 form 表单，跳转到支付宝支付页面
        return ServerResponseEntity.success(formStr);
    }

    @GetMapping(value="/top-up")
    public ServerResponseEntity<String> topUp(@RequestParam Long topUpOrderId) {
        log.info("topUpOrderId: {}", topUpOrderId);
        return ServerResponseEntity.success(alipayService.topUpWallet(topUpOrderId));
    }

    @GetMapping(value="/add-demand")
    public ServerResponseEntity<String> moreDemand(@RequestParam Long demandId) {
        return ServerResponseEntity.success(alipayService.moreDemandPayment(demandId));
    }

    @PostMapping(value="/ua/notify")
    public String tradeNotify(@RequestParam Map<String, String> paramsMap) {
        log.info("notifyData: {}", paramsMap);
        String outTradeNo = paramsMap.get("out_trade_no");
        if (outTradeNo.startsWith(MagicValue.TOP_UP_ORDER_PREFIX)) {
            return alipayService.topUpNotify(paramsMap);
        } else if (outTradeNo.startsWith(MagicValue.ADD_DEMAND_ORDER_PREFIX)) {
            return alipayService.addDemandOrderNotify(paramsMap);
        } else {
            return alipayService.tradeNotify(paramsMap);
        }
    }

    @GetMapping(value="queryOrder")
    public AlipayTradeQueryResponse queryOrder(@RequestParam Long orderId) {
        return alipayService.queryOrder(String.valueOf(orderId));
    }
}
