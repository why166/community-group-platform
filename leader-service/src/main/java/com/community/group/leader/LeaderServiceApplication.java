package com.community.group.leader;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 团长服务启动类
 * 提供团长入驻、佣金结算、社区管理等功能
 *
 * @author community-group
 * @since 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.community.group.common.feign")
@EnableScheduling
@MapperScan("com.community.group.leader.mapper")
@ComponentScan(basePackages = {"com.community.group.leader", "com.community.group.common"})
public class LeaderServiceApplication {

    /**
     * 应用程序入口
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(LeaderServiceApplication.class, args);
    }
}
