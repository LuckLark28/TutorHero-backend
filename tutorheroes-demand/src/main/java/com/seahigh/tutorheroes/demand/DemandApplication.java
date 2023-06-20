package com.seahigh.tutorheroes.demand;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@ComponentScan("com.seahigh.tutorheroes")
@SpringBootApplication
@EnableFeignClients(basePackages = {"com.seahigh.tutorheroes.remote.**.feign"})
public class DemandApplication {

        public static void main(String[] args) {
            SpringApplication.run(DemandApplication.class, args);
        }
}
