package com.aquaculture;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.aquaculture.mapper")
public class AquacultureSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(AquacultureSystemApplication.class, args);
        System.out.println("🐟 水产养殖管理系统启动成功！");
    }
}