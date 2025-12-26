package com.im.core;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * IM 核心服务启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.im.common", "com.im.core", "com.im.websocket", "com.im.admin", "com.im.openapi"})
@MapperScan({"com.im.core.mapper", "com.im.openapi.mapper"})
@EnableAsync
@EnableScheduling
public class ImCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(ImCoreApplication.class, args);
    }
}
