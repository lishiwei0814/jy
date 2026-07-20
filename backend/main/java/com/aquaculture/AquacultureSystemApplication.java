package com.aquaculture;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
@MapperScan("com.aquaculture.mapper")
public class AquacultureSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(AquacultureSystemApplication.class, args);
        log.info("水产养殖管理系统启动成功！");
    }
}