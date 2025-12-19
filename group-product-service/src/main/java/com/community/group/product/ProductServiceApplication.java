package com.community.group.product;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 商品服务启动类
 * 提供团购商品上架、预售库存、商品秒杀等功能
 *
 * @author community-group
 * @since 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.community.group.common.feign")
@EnableScheduling
@MapperScan("com.community.group.product.mapper")
@ComponentScan(basePackages = {"com.community.group.product", "com.community.group.common"})
public class ProductServiceApplication {

    /**
     * 应用程序入口
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}
