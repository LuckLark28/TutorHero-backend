package com.seahigh.tutorheroes.oss;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author wangyonggang
 * @date 2023/4/11
 * @description
 */
@SpringBootApplication(scanBasePackages = { "com.seahigh.tutorheroes" })
public class OSSApplication {
    public static void main(String[] args) {
        SpringApplication.run(OSSApplication.class, args);
    }
}
