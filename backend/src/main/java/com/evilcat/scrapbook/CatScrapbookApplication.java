package com.evilcat.scrapbook;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.evilcat.scrapbook.config.AppProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
@MapperScan("com.evilcat.scrapbook.mapper")
public class CatScrapbookApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatScrapbookApplication.class, args);
    }
}
