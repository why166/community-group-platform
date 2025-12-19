package com.community.group.leader.controller;

import com.community.group.common.result.Result;
import com.community.group.leader.config.CommissionConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 佣金配置控制器
 * 提供佣金配置查询接口，配置通过Nacos动态管理
 *
 * @author community-group
 * @since 1.0.0
 */
@Tag(name = "佣金配置", description = "佣金配置查询接口，支持Nacos动态刷新")
@RestController
@RequestMapping("/api/commission-config")
@RequiredArgsConstructor
public class CommissionConfigController {

    private final CommissionConfig commissionConfig;

    /**
     * 获取当前佣金配置
     * 配置值来自Nacos配置中心，支持动态刷新
     *
     * @return 佣金配置信息
     */
    @Operation(summary = "获取佣金配置", description = "获取当前佣金配置，支持Nacos动态刷新")
    @GetMapping
    public Result<CommissionConfig> getConfig() {
        return Result.success(commissionConfig);
    }
}
