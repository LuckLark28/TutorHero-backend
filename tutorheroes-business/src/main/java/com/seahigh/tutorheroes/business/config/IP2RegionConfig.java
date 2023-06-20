package com.seahigh.tutorheroes.business.config;

import lombok.Data;
import lombok.SneakyThrows;
import org.lionsoul.ip2region.xdb.Searcher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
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

    @Bean
    @SneakyThrows
    public Searcher getIp2RegionSearcher() {
        return Searcher.newWithFileOnly(dbPath);
    }
}
