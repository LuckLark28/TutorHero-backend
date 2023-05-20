package com.seahigh.tutorheroes.business;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @author wangyonggang
 * @date 2023/5/9
 * @description
 */
@SpringBootApplication(scanBasePackages = { "com.seahigh.tutorheroes" })
@EnableFeignClients(basePackages = {"com.seahigh.tutorheroes.remote.**.feign"})
public class BusinessApplication {
    public static void main(String[] args) {
        SpringApplication.run(BusinessApplication.class, args);
    }
}
