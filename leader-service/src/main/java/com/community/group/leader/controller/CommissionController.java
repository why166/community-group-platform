package com.community.group.leader.controller;

import com.community.group.common.result.PageResult;
import com.community.group.common.result.Result;
import com.community.group.leader.dto.CommissionWithdrawDTO;
import com.community.group.leader.service.CommissionService;
import com.community.group.leader.vo.CommissionRecordVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 佣金管理控制器
 * 提供佣金结算、提现、查询等接口
 *
 * @author community-group
 * @since 1.0.0
 */
@Tag(name = "佣金管理", description = "佣金结算、提现、查询等接口")
@RestController
@RequestMapping("/api/commission")
@RequiredArgsConstructor
public class CommissionController {

    private final CommissionService commissionService;

    /**
     * 佣金提现申请
     *
     * @param dto 提现参数
     * @return 提现记录ID
     */
    @Operation(summary = "佣金提现申请", description = "团长申请提现佣金")
    @PostMapping("/withdraw")
    public Result<Long> withdraw(@Valid @RequestBody CommissionWithdrawDTO dto) {
        Long recordId = commissionService.withdraw(dto);
        return Result.success(recordId, "提现申请提交成功");
    }

    /**
     * 结算佣金
     *
     * @param recordId 佣金记录ID
     * @return 操作结果
     */
    @Operation(summary = "结算佣金", description = "将待结算佣金转为可提现")
    @PostMapping("/settle/{recordId}")
    public Result<Void> settle(
            @Parameter(description = "佣金记录ID") @PathVariable("recordId") Long recordId) {
        commissionService.settle(recordId);
        return Result.success(null, "结算成功");
    }

    /**
     * 分页查询佣金记录
     *
     * @param leaderId 团长ID
     * @param type     类型
     * @param current  当前页
     * @param size     每页大小
     * @return 分页结果
     */
    @Operation(summary = "分页查询佣金记录", description = "根据条件分页查询佣金记录")
    @GetMapping("/page")
    public Result<PageResult<CommissionRecordVO>> page(
            @Parameter(description = "团长ID") @RequestParam(value = "leaderId", required = false) Long leaderId,
            @Parameter(description = "类型：1-收入，2-提现") @RequestParam(value = "type", required = false) Integer type,
            @Parameter(description = "当前页") @RequestParam(value = "current", defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(value = "size", defaultValue = "10") Long size) {
        PageResult<CommissionRecordVO> result = commissionService.page(leaderId, type, current, size);
        return Result.success(result);
    }

    /**
     * 获取团长佣金统计
     *
     * @param leaderId 团长ID
     * @return 佣金统计信息
     */
    @Operation(summary = "获取团长佣金统计", description = "获取团长的佣金统计信息")
    @GetMapping("/statistics/{leaderId}")
    public Result<CommissionService.CommissionStatVO> getStatistics(
            @Parameter(description = "团长ID") @PathVariable("leaderId") Long leaderId) {
        CommissionService.CommissionStatVO statistics = commissionService.getStatistics(leaderId);
        return Result.success(statistics);
    }

    /**
     * 批量结算佣金
     *
     * @return 结算的记录数
     */
    @Operation(summary = "批量结算佣金", description = "将所有待结算的佣金记录进行结算")
    @PostMapping("/batch-settle")
    public Result<Integer> batchSettle() {
        int count = commissionService.batchSettle();
        return Result.success(count, "批量结算完成，共结算" + count + "条记录");
    }

    /**
     * 按团长批量结算佣金
     *
     * @param leaderId 团长ID
     * @return 结算的记录数
     */
    @Operation(summary = "按团长批量结算佣金", description = "结算指定团长的所有待结算佣金")
    @PostMapping("/batch-settle/{leaderId}")
    public Result<Integer> batchSettleByLeader(
            @Parameter(description = "团长ID") @PathVariable("leaderId") Long leaderId) {
        int count = commissionService.batchSettleByLeader(leaderId);
        return Result.success(count, "批量结算完成，共结算" + count + "条记录");
    }

    /**
     * 升级团长佣金等级
     *
     * @param leaderId 团长ID
     * @return 操作结果
     */
    @Operation(summary = "升级团长佣金等级", description = "根据累计销售额升级团长佣金比例")
    @PostMapping("/upgrade-level/{leaderId}")
    public Result<Void> upgradeCommissionLevel(
            @Parameter(description = "团长ID") @PathVariable("leaderId") Long leaderId) {
        commissionService.upgradeCommissionLevel(leaderId);
        return Result.success(null, "等级升级检查完成");
    }

    /**
     * 批量升级所有团长佣金等级
     *
     * @return 升级的团长数
     */
    @Operation(summary = "批量升级团长等级", description = "批量升级所有团长的佣金等级")
    @PostMapping("/batch-upgrade-level")
    public Result<Integer> batchUpgradeCommissionLevel() {
        int count = commissionService.batchUpgradeCommissionLevel();
        return Result.success(count, "批量升级完成，共升级" + count + "位团长");
    }

    /**
     * 记录佣金收入（供其他服务调用）
     *
     * @param leaderId       团长ID
     * @param orderId        订单ID
     * @param orderAmount    订单金额
     * @param commissionRate 佣金比例
     * @return 操作结果
     */
    @Operation(summary = "记录佣金收入", description = "记录团长的佣金收入，供订单服务调用")
    @PostMapping("/record")
    public Result<Void> recordCommission(
            @Parameter(description = "团长ID") @RequestParam("leaderId") Long leaderId,
            @Parameter(description = "订单ID") @RequestParam("orderId") Long orderId,
            @Parameter(description = "订单金额") @RequestParam("orderAmount") java.math.BigDecimal orderAmount,
            @Parameter(description = "佣金比例") @RequestParam("commissionRate") java.math.BigDecimal commissionRate) {
        commissionService.recordIncome(leaderId, orderId, orderAmount, commissionRate);
        return Result.success(null, "佣金记录成功");
    }
}
