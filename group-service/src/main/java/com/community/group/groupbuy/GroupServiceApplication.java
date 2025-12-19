package com.community.group.groupbuy;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 拼团服务启动类
 * 提供拼团创建、拼团匹配、拼团失效等功能
 *
 * @author community-group
 * @since 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.community.group.common.feign")
@EnableScheduling
@MapperScan("com.community.group.groupbuy.mapper")
@ComponentScan(basePackages = {"com.community.group.groupbuy", "com.community.group.common"})
public class GroupServiceApplication {

    /**
     * 应用程序入口
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(GroupServiceApplication.class, args);
    }
}
