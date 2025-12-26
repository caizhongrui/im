package com.im.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * IM 管理后台服务启动类
 * 包含所有模块：core、admin、openapi、websocket
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.im.common", "com.im.core", "com.im.websocket", "com.im.admin", "com.im.openapi"})
@MapperScan({"com.im.core.mapper", "com.im.openapi.mapper", "com.im.admin.mapper"})
@EnableAsync
@EnableScheduling
public class ImAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(ImAdminApplication.class, args);
    }
}
