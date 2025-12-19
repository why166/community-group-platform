package com.community.group.leader.controller;

import com.community.group.common.result.PageResult;
import com.community.group.common.result.Result;
import com.community.group.leader.dto.CommunityDTO;
import com.community.group.leader.service.CommunityService;
import com.community.group.leader.vo.CommunityVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 社区管理控制器
 * 提供社区的增删改查接口
 *
 * @author community-group
 * @since 1.0.0
 */
@Tag(name = "社区管理", description = "社区的增删改查接口")
@RestController
@RequestMapping("/api/community")
@RequiredArgsConstructor
public class CommunityController {

    private final CommunityService communityService;

    /**
     * 创建社区
     *
     * @param dto 社区参数
     * @return 社区ID
     */
    @Operation(summary = "创建社区", description = "创建新的社区")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody CommunityDTO dto) {
        Long communityId = communityService.create(dto);
        return Result.success(communityId, "创建成功");
    }

    /**
     * 更新社区
     *
     * @param dto 社区参数
     * @return 操作结果
     */
    @Operation(summary = "更新社区", description = "更新社区信息")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody CommunityDTO dto) {
        communityService.update(dto);
        return Result.success(null, "更新成功");
    }

    /**
     * 获取社区详情
     *
     * @param id 社区ID
     * @return 社区信息
     */
    @Operation(summary = "获取社区详情", description = "根据ID获取社区详细信息")
    @GetMapping("/{id}")
    public Result<CommunityVO> getById(
            @Parameter(description = "社区ID") @PathVariable("id") Long id) {
        CommunityVO community = communityService.getById(id);
        return Result.success(community);
    }

    /**
     * 分页查询社区列表
     *
     * @param name    社区名称
     * @param city    城市
     * @param current 当前页
     * @param size    每页大小
     * @return 分页结果
     */
    @Operation(summary = "分页查询社区列表", description = "根据条件分页查询社区列表")
    @GetMapping("/page")
    public Result<PageResult<CommunityVO>> page(
            @Parameter(description = "社区名称") @RequestParam(value = "name", required = false) String name,
            @Parameter(description = "城市") @RequestParam(value = "city", required = false) String city,
            @Parameter(description = "当前页") @RequestParam(value = "current", defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(value = "size", defaultValue = "10") Long size) {
        PageResult<CommunityVO> result = communityService.page(name, city, current, size);
        return Result.success(result);
    }

    /**
     * 获取所有启用的社区列表
     *
     * @return 社区列表
     */
    @Operation(summary = "获取启用的社区列表", description = "获取所有启用状态的社区列表")
    @GetMapping("/list/enabled")
    public Result<List<CommunityVO>> listEnabled() {
        List<CommunityVO> list = communityService.listEnabled();
        return Result.success(list);
    }

    /**
     * 更新社区状态
     *
     * @param id     社区ID
     * @param status 状态
     * @return 操作结果
     */
    @Operation(summary = "更新社区状态", description = "启用或禁用社区")
    @PutMapping("/{id}/status/{status}")
    public Result<Void> updateStatus(
            @Parameter(description = "社区ID") @PathVariable("id") Long id,
            @Parameter(description = "状态：0-禁用，1-启用") @PathVariable("status") Integer status) {
        communityService.updateStatus(id, status);
        return Result.success(null, "状态更新成功");
    }

    /**
     * 删除社区
     *
     * @param id 社区ID
     * @return 操作结果
     */
    @Operation(summary = "删除社区", description = "删除指定社区")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "社区ID") @PathVariable("id") Long id) {
        communityService.delete(id);
        return Result.success(null, "删除成功");
    }

    /**
     * 绑定团长
     *
     * @param communityId 社区ID
     * @param leaderId    团长ID
     * @return 操作结果
     */
    @Operation(summary = "绑定团长", description = "为社区绑定团长")
    @PutMapping("/{communityId}/bind-leader/{leaderId}")
    public Result<Void> bindLeader(
            @Parameter(description = "社区ID") @PathVariable("communityId") Long communityId,
            @Parameter(description = "团长ID") @PathVariable("leaderId") Long leaderId) {
        communityService.bindLeader(communityId, leaderId);
        return Result.success(null, "绑定成功");
    }
}
