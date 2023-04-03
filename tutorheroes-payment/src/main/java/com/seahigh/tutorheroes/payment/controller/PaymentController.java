package com.seahigh.tutorheroes.payment.controller;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("/payment")
public class PaymentController {
    private static final Logger log = LoggerFactory.getLogger(ServerResponseEntity.class);

    @GetMapping(value="/ping")
    public ServerResponseEntity<String> ping() {
        log.info("ping");
        return ServerResponseEntity.success("pong");
    }
}
