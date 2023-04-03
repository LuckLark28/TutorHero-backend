package com.seahigh.tutorheroes.university.controller;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("/university")
public class UniversityController {
    @GetMapping("/ping")
    public ServerResponseEntity<String> ping() {
        return ServerResponseEntity.success("university pong");
    }

}
