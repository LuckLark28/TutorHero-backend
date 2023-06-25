package com.seahigh.tutorheroes.wallet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = { "com.seahigh.tutorheroes" })
@EnableFeignClients(basePackages = {"com.seahigh.tutorheroes.remote.**.feign"})
public class WalletApplication {
    public static void main(String[] args) {
        SpringApplication.run(WalletApplication.class, args);
    }
}
