package com.brandable.backend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.brandable.backend.mapper")
public class BrandableApplication {

    public static void main(String[] args) {
        SpringApplication.run(BrandableApplication.class, args);
    }
}
