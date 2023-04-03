package com.seahigh.tutorheroes.ability.controller;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AbilityController {
    @GetMapping("/ping")
    public ServerResponseEntity<String> ping() {
        return ServerResponseEntity.success("ability pong");
    }
}
