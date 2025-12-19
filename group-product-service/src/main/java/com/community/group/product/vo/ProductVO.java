package com.community.group.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品VO
 * 用于返回商品信息给前端
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "商品信息")
public class ProductVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID
     */
    @Schema(description = "商品ID")
    private Long id;

    /**
     * 商品名称
     */
    @Schema(description = "商品名称")
    private String name;

    /**
     * 商品副标题
     */
    @Schema(description = "商品副标题")
    private String subtitle;

    /**
     * 商品分类ID
     */
    @Schema(description = "商品分类ID")
    private Long categoryId;

    /**
     * 商品分类名称
     */
    @Schema(description = "商品分类名称")
    private String categoryName;

    /**
     * 商品主图
     */
    @Schema(description = "商品主图")
    private String mainImage;

    /**
     * 商品图片列表
     */
    @Schema(description = "商品图片列表")
    private String images;

    /**
     * 商品详情
     */
    @Schema(description = "商品详情")
    private String detail;

    /**
     * 原价
     */
    @Schema(description = "原价")
    private BigDecimal originalPrice;

    /**
     * 团购价
     */
    @Schema(description = "团购价")
    private BigDecimal groupPrice;

    /**
     * 总库存
     */
    @Schema(description = "总库存")
    private Integer totalStock;

    /**
     * 可用库存
     */
    @Schema(description = "可用库存")
    private Integer availableStock;

    /**
     * 销量
     */
    @Schema(description = "销量")
    private Integer salesCount;

    /**
     * 单位
     */
    @Schema(description = "单位")
    private String unit;

    /**
     * 商品规格
     */
    @Schema(description = "商品规格")
    private String specification;

    /**
     * 状态：0-下架，1-上架，2-预售
     */
    @Schema(description = "状态")
    private Integer status;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述")
    private String statusDesc;

    /**
     * 预售开始时间
     */
    @Schema(description = "预售开始时间")
    private LocalDateTime presaleStartTime;

    /**
     * 预售结束时间
     */
    @Schema(description = "预售结束时间")
    private LocalDateTime presaleEndTime;

    /**
     * 是否为秒杀商品
     */
    @Schema(description = "是否为秒杀商品")
    private Integer isSeckill;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 开团人数（几人可开团）
     */
    @Schema(description = "开团人数")
    private Integer groupSize;
}
