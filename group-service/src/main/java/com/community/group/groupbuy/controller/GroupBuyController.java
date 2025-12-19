package com.community.group.groupbuy.controller;

import com.community.group.common.result.PageResult;
import com.community.group.common.result.Result;
import com.community.group.groupbuy.dto.GroupBuyCreateDTO;
import com.community.group.groupbuy.dto.GroupBuyJoinDTO;
import com.community.group.groupbuy.service.GroupBuyService;
import com.community.group.groupbuy.vo.GroupBuyVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 拼团管理控制器
 * 提供拼团创建、参与、查询等接口
 *
 * @author community-group
 * @since 1.0.0
 */
@Tag(name = "拼团管理", description = "拼团创建、参与、查询等接口")
@RestController
@RequestMapping("/api/group")
@RequiredArgsConstructor
public class GroupBuyController {

    private final GroupBuyService groupBuyService;

    /**
     * 创建拼团
     *
     * @param dto 创建拼团参数
     * @return 拼团ID
     */
    @Operation(summary = "创建拼团", description = "发起一个新的拼团")
    @PostMapping("/create")
    public Result<Long> create(@Valid @RequestBody GroupBuyCreateDTO dto) {
        Long groupId = groupBuyService.create(dto);
        return Result.success(groupId, "创建成功");
    }

    /**
     * 参与拼团
     *
     * @param dto 参与拼团参数
     * @return 成员ID
     */
    @Operation(summary = "参与拼团", description = "加入一个已存在的拼团")
    @PostMapping("/join")
    public Result<Long> join(@Valid @RequestBody GroupBuyJoinDTO dto) {
        Long memberId = groupBuyService.join(dto);
        return Result.success(memberId, "参与成功");
    }

    /**
     * 获取拼团详情
     *
     * @param id 拼团ID
     * @return 拼团详情
     */
    @Operation(summary = "获取拼团详情", description = "根据ID获取拼团详细信息")
    @GetMapping("/{id}")
    public Result<GroupBuyVO> getById(
            @Parameter(description = "拼团ID") @PathVariable("id") Long id) {
        GroupBuyVO groupBuy = groupBuyService.getById(id);
        return Result.success(groupBuy);
    }

    /**
     * 根据拼团编号获取详情
     *
     * @param groupNo 拼团编号
     * @return 拼团详情
     */
    @Operation(summary = "根据编号获取拼团", description = "根据拼团编号获取拼团详细信息")
    @GetMapping("/no/{groupNo}")
    public Result<GroupBuyVO> getByGroupNo(
            @Parameter(description = "拼团编号") @PathVariable("groupNo") String groupNo) {
        GroupBuyVO groupBuy = groupBuyService.getByGroupNo(groupNo);
        return Result.success(groupBuy);
    }

    /**
     * 分页查询拼团列表
     *
     * @param productId   商品ID
     * @param communityId 社区ID
     * @param status      状态
     * @param current     当前页
     * @param size        每页大小
     * @return 分页结果
     */
    @Operation(summary = "分页查询拼团列表", description = "根据条件分页查询拼团列表")
    @GetMapping("/page")
    public Result<PageResult<GroupBuyVO>> page(
            @Parameter(description = "商品ID") @RequestParam(value = "productId", required = false) Long productId,
            @Parameter(description = "社区ID") @RequestParam(value = "communityId", required = false) Long communityId,
            @Parameter(description = "状态") @RequestParam(value = "status", required = false) Integer status,
            @Parameter(description = "当前页") @RequestParam(value = "current", defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(value = "size", defaultValue = "10") Long size) {
        PageResult<GroupBuyVO> result = groupBuyService.page(productId, communityId, status, current, size);
        return Result.success(result);
    }

    /**
     * 获取用户参与的拼团列表
     *
     * @param userId 用户ID
     * @param status 状态
     * @return 拼团列表
     */
    @Operation(summary = "获取用户拼团列表", description = "获取用户参与的拼团列表")
    @GetMapping("/user/{userId}")
    public Result<List<GroupBuyVO>> listByUser(
            @Parameter(description = "用户ID") @PathVariable("userId") Long userId,
            @Parameter(description = "状态") @RequestParam(value = "status", required = false) Integer status) {
        List<GroupBuyVO> list = groupBuyService.listByUser(userId, status);
        return Result.success(list);
    }

    /**
     * 获取可参与的拼团列表（拼团匹配）
     *
     * @param productId   商品ID
     * @param communityId 社区ID
     * @param limit       数量限制
     * @return 拼团列表
     */
    @Operation(summary = "获取可参与的拼团", description = "获取可以参与的拼团列表，用于拼团匹配")
    @GetMapping("/available")
    public Result<List<GroupBuyVO>> listAvailable(
            @Parameter(description = "商品ID") @RequestParam("productId") Long productId,
            @Parameter(description = "社区ID") @RequestParam(value = "communityId", required = false) Long communityId,
            @Parameter(description = "数量限制") @RequestParam(value = "limit", defaultValue = "5") Integer limit) {
        List<GroupBuyVO> list = groupBuyService.listAvailable(productId, communityId, limit);
        return Result.success(list);
    }

    /**
     * 取消拼团
     *
     * @param groupId 拼团ID
     * @param userId  用户ID
     * @return 操作结果
     */
    @Operation(summary = "取消拼团", description = "团长取消拼团")
    @PostMapping("/{groupId}/cancel")
    public Result<Void> cancel(
            @Parameter(description = "拼团ID") @PathVariable("groupId") Long groupId,
            @Parameter(description = "用户ID") @RequestParam("userId") Long userId) {
        groupBuyService.cancel(groupId, userId);
        return Result.success(null, "取消成功");
    }

    /**
     * 手动处理过期拼团
     *
     * @return 操作结果
     */
    @Operation(summary = "处理过期拼团", description = "手动触发处理过期拼团")
    @PostMapping("/handle-expired")
    public Result<Void> handleExpired() {
        groupBuyService.handleExpired();
        return Result.success(null, "处理完成");
    }

    /**
     * 自动匹配拼团
     *
     * @param productId   商品ID
     * @param communityId 社区ID
     * @param userId      用户ID
     * @param nickname    用户昵称
     * @param avatar      用户头像
     * @param quantity    购买数量
     * @return 拼团ID
     */
    @Operation(summary = "自动匹配拼团", description = "为用户自动匹配一个合适的拼团，如果没有则创建新拼团")
    @PostMapping("/auto-match")
    public Result<Long> autoMatch(
            @Parameter(description = "商品ID") @RequestParam("productId") Long productId,
            @Parameter(description = "社区ID") @RequestParam(value = "communityId", required = false) Long communityId,
            @Parameter(description = "用户ID") @RequestParam("userId") Long userId,
            @Parameter(description = "用户昵称") @RequestParam(value = "nickname", required = false) String nickname,
            @Parameter(description = "用户头像") @RequestParam(value = "avatar", required = false) String avatar,
            @Parameter(description = "购买数量") @RequestParam(value = "quantity", defaultValue = "1") Integer quantity) {
        Long groupId = groupBuyService.autoMatch(productId, communityId, userId, nickname, avatar, quantity);
        return Result.success(groupId, "匹配成功");
    }

    /**
     * 获取拼团统计信息
     *
     * @param communityId 社区ID
     * @return 统计信息
     */
    @Operation(summary = "获取拼团统计", description = "获取拼团统计信息")
    @GetMapping("/statistics")
    public Result<GroupBuyService.GroupStatVO> getStatistics(
            @Parameter(description = "社区ID") @RequestParam(value = "communityId", required = false) Long communityId) {
        GroupBuyService.GroupStatVO statistics = groupBuyService.getStatistics(communityId);
        return Result.success(statistics);
    }
}
