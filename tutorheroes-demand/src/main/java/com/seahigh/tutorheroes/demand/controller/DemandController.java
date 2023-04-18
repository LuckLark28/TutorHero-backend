package com.seahigh.tutorheroes.demand.controller;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/demand")
public class DemandController {
    @GetMapping("/ping")
    public ServerResponseEntity<String> ping() {
        return ServerResponseEntity.success("demand pong");
    }

}
