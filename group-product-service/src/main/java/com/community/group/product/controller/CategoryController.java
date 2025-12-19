package com.community.group.product.controller;

import com.community.group.common.result.Result;
import com.community.group.product.service.CategoryService;
import com.community.group.product.vo.CategoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品分类控制器
 * 提供商品分类的查询接口
 *
 * @author community-group
 * @since 1.0.0
 */
@Tag(name = "商品分类", description = "商品分类查询接口")
@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 获取分类树形结构
     *
     * @return 分类树
     */
    @Operation(summary = "获取分类树", description = "获取商品分类的树形结构")
    @GetMapping("/tree")
    public Result<List<CategoryVO>> getTree() {
        List<CategoryVO> tree = categoryService.getTree();
        return Result.success(tree);
    }

    /**
     * 获取分类详情
     *
     * @param id 分类ID
     * @return 分类信息
     */
    @Operation(summary = "获取分类详情", description = "根据ID获取分类详细信息")
    @GetMapping("/{id}")
    public Result<CategoryVO> getById(
            @Parameter(description = "分类ID") @PathVariable("id") Long id) {
        CategoryVO category = categoryService.getById(id);
        return Result.success(category);
    }

    /**
     * 获取启用的分类列表
     *
     * @return 分类列表
     */
    @Operation(summary = "获取启用的分类", description = "获取所有启用状态的分类列表")
    @GetMapping("/list/enabled")
    public Result<List<CategoryVO>> listEnabled() {
        List<CategoryVO> list = categoryService.listEnabled();
        return Result.success(list);
    }
}
