package com.community.group.product.controller;

import com.community.group.common.result.PageResult;
import com.community.group.common.result.Result;
import com.community.group.product.dto.ProductDTO;
import com.community.group.product.dto.ProductQueryDTO;
import com.community.group.product.service.ProductService;
import com.community.group.product.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品管理控制器
 * 提供商品的增删改查接口
 *
 * @author community-group
 * @since 1.0.0
 */
@Tag(name = "商品管理", description = "商品的增删改查接口")
@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * 创建商品
     *
     * @param dto 商品参数
     * @return 商品ID
     */
    @Operation(summary = "创建商品", description = "创建新的商品")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody ProductDTO dto) {
        Long productId = productService.create(dto);
        return Result.success(productId, "创建成功");
    }

    /**
     * 更新商品
     *
     * @param dto 商品参数
     * @return 操作结果
     */
    @Operation(summary = "更新商品", description = "更新商品信息")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody ProductDTO dto) {
        productService.update(dto);
        return Result.success(null, "更新成功");
    }

    /**
     * 获取商品详情
     *
     * @param id 商品ID
     * @return 商品信息
     */
    @Operation(summary = "获取商品详情", description = "根据ID获取商品详细信息")
    @GetMapping("/{id}")
    public Result<ProductVO> getById(
            @Parameter(description = "商品ID") @PathVariable("id") Long id) {
        ProductVO product = productService.getById(id);
        return Result.success(product);
    }

    /**
     * 分页查询商品列表
     *
     * @param dto 查询参数
     * @return 分页结果
     */
    @Operation(summary = "分页查询商品列表", description = "根据条件分页查询商品列表")
    @PostMapping("/page")
    public Result<PageResult<ProductVO>> page(@RequestBody ProductQueryDTO dto) {
        PageResult<ProductVO> result = productService.page(dto);
        return Result.success(result);
    }

    /**
     * 获取热门商品列表
     *
     * @param limit 数量限制
     * @return 商品列表
     */
    @Operation(summary = "获取热门商品", description = "获取销量最高的商品列表")
    @GetMapping("/hot")
    public Result<List<ProductVO>> listHot(
            @Parameter(description = "数量限制") @RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        List<ProductVO> list = productService.listHot(limit);
        return Result.success(list);
    }

    /**
     * 商品上架
     *
     * @param id 商品ID
     * @return 操作结果
     */
    @Operation(summary = "商品上架", description = "将商品上架")
    @PutMapping("/{id}/on-shelf")
    public Result<Void> onShelf(
            @Parameter(description = "商品ID") @PathVariable("id") Long id) {
        productService.onShelf(id);
        return Result.success(null, "上架成功");
    }

    /**
     * 商品下架
     *
     * @param id 商品ID
     * @return 操作结果
     */
    @Operation(summary = "商品下架", description = "将商品下架")
    @PutMapping("/{id}/off-shelf")
    public Result<Void> offShelf(
            @Parameter(description = "商品ID") @PathVariable("id") Long id) {
        productService.offShelf(id);
        return Result.success(null, "下架成功");
    }

    /**
     * 删除商品
     *
     * @param id 商品ID
     * @return 操作结果
     */
    @Operation(summary = "删除商品", description = "删除指定商品")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "商品ID") @PathVariable("id") Long id) {
        productService.delete(id);
        return Result.success(null, "删除成功");
    }

    /**
     * 预热商品库存
     *
     * @param id 商品ID
     * @return 操作结果
     */
    @Operation(summary = "预热商品库存", description = "将商品库存预热到Redis")
    @PostMapping("/{id}/warm-up")
    public Result<Void> warmUpStock(
            @Parameter(description = "商品ID") @PathVariable("id") Long id) {
        productService.warmUpStock(id);
        return Result.success(null, "库存预热成功");
    }

    /**
     * 扣减商品库存（供其他服务调用）
     *
     * @param productId 商品ID
     * @param quantity  数量
     * @return 操作结果
     */
    @Operation(summary = "扣减库存", description = "扣减商品库存，供订单服务调用")
    @PostMapping("/{productId}/deduct-stock")
    public Result<Boolean> deductStock(
            @Parameter(description = "商品ID") @PathVariable("productId") Long productId,
            @Parameter(description = "数量") @RequestParam("quantity") Integer quantity) {
        boolean success = productService.deductStock(productId, quantity);
        if (success) {
            return Result.success(true, "库存扣减成功");
        } else {
            return Result.fail("库存不足");
        }
    }

    /**
     * 恢复商品库存（供其他服务调用）
     *
     * @param productId 商品ID
     * @param quantity  数量
     * @return 操作结果
     */
    @Operation(summary = "恢复库存", description = "恢复商品库存，供订单取消时调用")
    @PostMapping("/{productId}/restore-stock")
    public Result<Boolean> restoreStock(
            @Parameter(description = "商品ID") @PathVariable("productId") Long productId,
            @Parameter(description = "数量") @RequestParam("quantity") Integer quantity) {
        productService.restoreStock(productId, quantity);
        return Result.success(true, "库存恢复成功");
    }
}
