package com.seahigh.tutorheroes.tutor.controller;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("/tutor")
public class TutorController {
    @GetMapping("/ping")
    public ServerResponseEntity<String> ping() {
        return ServerResponseEntity.success("tutor pong");
    }
}
