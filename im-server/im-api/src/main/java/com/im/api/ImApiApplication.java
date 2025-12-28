package com.im.api;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * IM API 服务启动类（客户端 API 入口）
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.im.common", "com.im.core", "com.im.websocket", "com.im.api"})
@MapperScan("com.im.core.mapper")
@EnableAsync
@EnableScheduling
public class ImApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ImApiApplication.class, args);
    }
}
