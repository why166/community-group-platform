package com.community.group.leader.controller;

import com.community.group.common.result.PageResult;
import com.community.group.common.result.Result;
import com.community.group.leader.dto.LeaderApplyDTO;
import com.community.group.leader.dto.LeaderAuditDTO;
import com.community.group.leader.dto.LeaderQueryDTO;
import com.community.group.leader.service.LeaderService;
import com.community.group.leader.vo.LeaderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 团长管理控制器
 * 提供团长入驻、审核、查询等接口
 *
 * @author community-group
 * @since 1.0.0
 */
@Tag(name = "团长管理", description = "团长入驻、审核、查询等接口")
@RestController
@RequestMapping("/api/leader")
@RequiredArgsConstructor
public class LeaderController {

    private final LeaderService leaderService;

    /**
     * 团长入驻申请
     *
     * @param dto 入驻申请参数
     * @return 团长ID
     */
    @Operation(summary = "团长入驻申请", description = "提交团长入驻申请，等待审核")
    @PostMapping("/apply")
    public Result<Long> apply(@Valid @RequestBody LeaderApplyDTO dto) {
        Long leaderId = leaderService.apply(dto);
        return Result.success(leaderId, "入驻申请提交成功，请等待审核");
    }

    /**
     * 团长审核
     *
     * @param dto 审核参数
     * @return 操作结果
     */
    @Operation(summary = "团长审核", description = "审核团长入驻申请")
    @PostMapping("/audit")
    public Result<Void> audit(@Valid @RequestBody LeaderAuditDTO dto) {
        leaderService.audit(dto);
        return Result.success(null, "审核完成");
    }

    /**
     * 获取团长详情
     *
     * @param id 团长ID
     * @return 团长信息
     */
    @Operation(summary = "获取团长详情", description = "根据ID获取团长详细信息")
    @GetMapping("/{id}")
    public Result<LeaderVO> getById(
            @Parameter(description = "团长ID") @PathVariable("id") Long id) {
        LeaderVO leader = leaderService.getById(id);
        return Result.success(leader);
    }

    /**
     * 根据手机号获取团长信息
     *
     * @param phone 手机号
     * @return 团长信息
     */
    @Operation(summary = "根据手机号获取团长", description = "根据手机号获取团长信息")
    @GetMapping("/phone/{phone}")
    public Result<LeaderVO> getByPhone(
            @Parameter(description = "手机号") @PathVariable("phone") String phone) {
        LeaderVO leader = leaderService.getByPhone(phone);
        return Result.success(leader);
    }

    /**
     * 分页查询团长列表
     *
     * @param dto 查询参数
     * @return 分页结果
     */
    @Operation(summary = "分页查询团长列表", description = "根据条件分页查询团长列表")
    @PostMapping("/page")
    public Result<PageResult<LeaderVO>> page(@RequestBody LeaderQueryDTO dto) {
        PageResult<LeaderVO> result = leaderService.page(dto);
        return Result.success(result);
    }

    /**
     * 更新团长状态
     *
     * @param id     团长ID
     * @param status 状态
     * @return 操作结果
     */
    @Operation(summary = "更新团长状态", description = "启用或禁用团长")
    @PutMapping("/{id}/status/{status}")
    public Result<Void> updateStatus(
            @Parameter(description = "团长ID") @PathVariable("id") Long id,
            @Parameter(description = "状态：1-启用，3-禁用") @PathVariable("status") Integer status) {
        leaderService.updateStatus(id, status);
        return Result.success(null, "状态更新成功");
    }

    /**
     * 更新团长佣金比例
     *
     * @param id             团长ID
     * @param commissionRate 佣金比例
     * @return 操作结果
     */
    @Operation(summary = "更新团长佣金比例", description = "设置团长的佣金比例")
    @PutMapping("/{id}/commission-rate")
    public Result<Void> updateCommissionRate(
            @Parameter(description = "团长ID") @PathVariable("id") Long id,
            @Parameter(description = "佣金比例") @RequestParam("commissionRate") BigDecimal commissionRate) {
        leaderService.updateCommissionRate(id, commissionRate);
        return Result.success(null, "佣金比例更新成功");
    }

    /**
     * 删除团长
     *
     * @param id 团长ID
     * @return 操作结果
     */
    @Operation(summary = "删除团长", description = "删除指定团长")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "团长ID") @PathVariable("id") Long id) {
        leaderService.delete(id);
        return Result.success(null, "删除成功");
    }
}
