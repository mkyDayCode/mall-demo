package com.mky.scsx;


import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.mky.scsx.mapper")
@EnableScheduling
public class ScsxApplication {
    public static void main(String[] args) {
        SpringApplication.run(ScsxApplication.class, args);
    }
}