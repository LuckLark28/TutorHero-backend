package com.seahigh.tutorheroes.demand;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@ComponentScan("com.seahigh.tutorheroes")
@SpringBootApplication
public class DemandApplication {

        public static void main(String[] args) {
            SpringApplication.run(DemandApplication.class, args);
        }
}
