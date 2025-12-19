package com.community.group.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 用户服务启动类
 * 提供用户注册、登录、认证等功能
 *
 * @author community-group
 * @since 1.0.0
 */
@SpringBootApplication(scanBasePackages = {"com.community.group"})
@EnableDiscoveryClient
@MapperScan("com.community.group.user.mapper")
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
