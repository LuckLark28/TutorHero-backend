package com.seahigh.tutorheroes.business.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @author wangyonggang
 * @date 2023/6/7
 * @description
 */
@Configuration
@Data
public class IP2RegionConfig {
    @Value("${ip2region.db-path}")
    private String dbPath;
}
