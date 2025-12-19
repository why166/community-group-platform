package com.community.group.leader.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 佣金配置类
 * 基于 Nacos Config 实现团长佣金比例动态配置
 * 使用 @RefreshScope 支持配置热更新，无需重启服务
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "commission")
public class CommissionConfig {

    /**
     * 默认佣金比例（百分比）
     * 新团长入驻时使用此默认值
     */
    private BigDecimal defaultRate = new BigDecimal("5.00");

    /**
     * 最低佣金比例（百分比）
     */
    private BigDecimal minRate = new BigDecimal("1.00");

    /**
     * 最高佣金比例（百分比）
     */
    private BigDecimal maxRate = new BigDecimal("30.00");

    /**
     * VIP团长佣金比例（百分比）
     * 销售额达到一定标准后可升级为VIP
     */
    private BigDecimal vipRate = new BigDecimal("8.00");

    /**
     * 超级团长佣金比例（百分比）
     */
    private BigDecimal superRate = new BigDecimal("10.00");

    /**
     * 最低提现金额
     */
    private BigDecimal minWithdrawAmount = new BigDecimal("10.00");

    /**
     * 提现手续费比例（百分比）
     */
    private BigDecimal withdrawFeeRate = new BigDecimal("0.00");
}
