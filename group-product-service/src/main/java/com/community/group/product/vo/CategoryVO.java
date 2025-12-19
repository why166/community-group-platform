package com.community.group.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 商品分类VO
 * 用于返回商品分类信息给前端
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "商品分类信息")
public class CategoryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分类ID
     */
    @Schema(description = "分类ID")
    private Long id;

    /**
     * 分类名称
     */
    @Schema(description = "分类名称")
    private String name;

    /**
     * 父分类ID
     */
    @Schema(description = "父分类ID")
    private Long parentId;

    /**
     * 分类层级
     */
    @Schema(description = "分类层级")
    private Integer level;

    /**
     * 分类图标
     */
    @Schema(description = "分类图标")
    private String icon;

    /**
     * 分类图片
     */
    @Schema(description = "分类图片")
    private String image;

    /**
     * 排序值
     */
    @Schema(description = "排序值")
    private Integer sortOrder;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer status;

    /**
     * 子分类列表
     */
    @Schema(description = "子分类列表")
    private List<CategoryVO> children;
}
