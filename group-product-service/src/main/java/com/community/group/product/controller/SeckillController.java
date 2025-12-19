package com.community.group.product.controller;

import com.community.group.common.result.PageResult;
import com.community.group.common.result.Result;
import com.community.group.product.dto.SeckillProductDTO;
import com.community.group.product.service.SeckillService;
import com.community.group.product.vo.SeckillProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 秒杀管理控制器
 * 提供秒杀活动的管理和秒杀接口
 *
 * @author community-group
 * @since 1.0.0
 */
@Tag(name = "秒杀管理", description = "秒杀活动的管理和秒杀接口")
@RestController
@RequestMapping("/api/seckill")
@RequiredArgsConstructor
public class SeckillController {

    private final SeckillService seckillService;

    /**
     * 创建秒杀活动
     *
     * @param dto 秒杀商品参数
     * @return 秒杀商品ID
     */
    @Operation(summary = "创建秒杀活动", description = "创建新的秒杀活动")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody SeckillProductDTO dto) {
        Long seckillId = seckillService.create(dto);
        return Result.success(seckillId, "创建成功");
    }

    /**
     * 更新秒杀活动
     *
     * @param dto 秒杀商品参数
     * @return 操作结果
     */
    @Operation(summary = "更新秒杀活动", description = "更新秒杀活动信息")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody SeckillProductDTO dto) {
        seckillService.update(dto);
        return Result.success(null, "更新成功");
    }

    /**
     * 获取秒杀商品详情
     *
     * @param id 秒杀商品ID
     * @return 秒杀商品信息
     */
    @Operation(summary = "获取秒杀商品详情", description = "根据ID获取秒杀商品详细信息")
    @GetMapping("/{id}")
    public Result<SeckillProductVO> getById(
            @Parameter(description = "秒杀商品ID") @PathVariable("id") Long id) {
        SeckillProductVO seckillProduct = seckillService.getById(id);
        return Result.success(seckillProduct);
    }

    /**
     * 分页查询秒杀商品列表
     *
     * @param status  状态
     * @param current 当前页
     * @param size    每页大小
     * @return 分页结果
     */
    @Operation(summary = "分页查询秒杀商品列表", description = "根据条件分页查询秒杀商品列表")
    @GetMapping("/page")
    public Result<PageResult<SeckillProductVO>> page(
            @Parameter(description = "状态") @RequestParam(value = "status", required = false) Integer status,
            @Parameter(description = "当前页") @RequestParam(value = "current", defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(value = "size", defaultValue = "10") Long size) {
        PageResult<SeckillProductVO> result = seckillService.page(status, current, size);
        return Result.success(result);
    }

    /**
     * 获取进行中的秒杀商品列表
     *
     * @return 秒杀商品列表
     */
    @Operation(summary = "获取进行中的秒杀", description = "获取所有进行中的秒杀商品列表")
    @GetMapping("/ongoing")
    public Result<List<SeckillProductVO>> listOngoing() {
        List<SeckillProductVO> list = seckillService.listOngoing();
        return Result.success(list);
    }

    /**
     * 取消秒杀活动
     *
     * @param id 秒杀商品ID
     * @return 操作结果
     */
    @Operation(summary = "取消秒杀活动", description = "取消指定的秒杀活动")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(
            @Parameter(description = "秒杀商品ID") @PathVariable("id") Long id) {
        seckillService.cancel(id);
        return Result.success(null, "取消成功");
    }

    /**
     * 执行秒杀
     *
     * @param seckillId 秒杀商品ID
     * @param userId    用户ID
     * @param quantity  数量
     * @return 操作结果
     */
    @Operation(summary = "执行秒杀", description = "用户参与秒杀抢购")
    @PostMapping("/{seckillId}/do")
    public Result<Boolean> doSeckill(
            @Parameter(description = "秒杀商品ID") @PathVariable("seckillId") Long seckillId,
            @Parameter(description = "用户ID") @RequestParam("userId") Long userId,
            @Parameter(description = "数量") @RequestParam(value = "quantity", defaultValue = "1") Integer quantity) {
        boolean success = seckillService.doSeckill(seckillId, userId, quantity);
        if (success) {
            return Result.success(true, "秒杀成功");
        } else {
            return Result.fail("秒杀失败，请稍后重试");
        }
    }

    /**
     * 预热秒杀库存
     *
     * @param id 秒杀商品ID
     * @return 操作结果
     */
    @Operation(summary = "预热秒杀库存", description = "将秒杀库存预热到Redis")
    @PostMapping("/{id}/warm-up")
    public Result<Void> warmUpStock(
            @Parameter(description = "秒杀商品ID") @PathVariable("id") Long id) {
        seckillService.warmUpSeckillStock(id);
        return Result.success(null, "库存预热成功");
    }

    /**
     * 刷新秒杀活动状态
     *
     * @return 操作结果
     */
    @Operation(summary = "刷新秒杀状态", description = "刷新所有秒杀活动的状态")
    @PostMapping("/refresh-status")
    public Result<Void> refreshStatus() {
        seckillService.refreshSeckillStatus();
        return Result.success(null, "状态刷新成功");
    }
}
