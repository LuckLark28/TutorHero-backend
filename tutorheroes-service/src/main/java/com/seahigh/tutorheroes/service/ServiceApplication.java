package com.seahigh.tutorheroes.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = { "com.seahigh.tutorheroes" })
@EnableFeignClients(basePackages = {"com.seahigh.tutorheroes.remote.**.feign"})
public class ServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServiceApplication.class, args);
    }
}
