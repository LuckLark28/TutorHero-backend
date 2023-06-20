package com.seahigh.tutorheroes.backstage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = { "com.seahigh.tutorheroes" })
public class BackStageApplication {
    public static void main(String[] args) {
        SpringApplication.run(BackStageApplication.class, args);
    }
}
