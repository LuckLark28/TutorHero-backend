package com.seahigh.tutorheroes.payment.controller;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.payment.DTO.PaymentQueryDTO;
import com.seahigh.tutorheroes.payment.service.PaymentService;
import com.seahigh.tutorheroes.remote.payment.model.Payment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author wangyonggang
 * @date 2023/6/26
 * @description
 */
@RestController
@RequestMapping
public class PaymentController {
    @Resource
    private PaymentService paymentService;

    @GetMapping("/bill-list")
    public ServerResponseEntity<PageVO<Payment>> getBillList(@Valid PageDTO pageDTO, PaymentQueryDTO paymentQueryDTO) {
        return ServerResponseEntity.success(paymentService.getBillList(pageDTO, paymentQueryDTO));
    }
}
