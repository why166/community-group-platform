package com.community.group.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品DTO
 * 用于接收商品创建和更新的请求参数
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "商品参数")
public class ProductDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID（更新时使用）
     */
    @Schema(description = "商品ID")
    private Long id;

    /**
     * 商品名称
     */
    @Schema(description = "商品名称", required = true, example = "新鲜苹果")
    @NotBlank(message = "商品名称不能为空")
    private String name;

    /**
     * 商品副标题
     */
    @Schema(description = "商品副标题", example = "产地直发，新鲜到家")
    private String subtitle;

    /**
     * 商品分类ID
     */
    @Schema(description = "商品分类ID", required = true, example = "1")
    @NotNull(message = "商品分类不能为空")
    private Long categoryId;

    /**
     * 商品主图
     */
    @Schema(description = "商品主图", example = "https://example.com/apple.jpg")
    private String mainImage;

    /**
     * 商品图片列表（JSON数组）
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
    @Schema(description = "原价", required = true, example = "10.00")
    @NotNull(message = "原价不能为空")
    @DecimalMin(value = "0.01", message = "原价必须大于0")
    private BigDecimal originalPrice;

    /**
     * 团购价
     */
    @Schema(description = "团购价", required = true, example = "8.00")
    @NotNull(message = "团购价不能为空")
    @DecimalMin(value = "0.01", message = "团购价必须大于0")
    private BigDecimal groupPrice;

    /**
     * 成本价
     */
    @Schema(description = "成本价", example = "5.00")
    private BigDecimal costPrice;

    /**
     * 总库存
     */
    @Schema(description = "总库存", required = true, example = "1000")
    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能为负数")
    private Integer totalStock;

    /**
     * 单位
     */
    @Schema(description = "单位", example = "斤")
    private String unit;

    /**
     * 重量（克）
     */
    @Schema(description = "重量（克）", example = "500")
    private Integer weight;

    /**
     * 商品规格
     */
    @Schema(description = "商品规格", example = "500g/份")
    private String specification;

    /**
     * 状态：0-下架，1-上架，2-预售
     */
    @Schema(description = "状态", example = "1")
    private Integer status;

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
     * 排序值
     */
    @Schema(description = "排序值", example = "100")
    private Integer sortOrder;

    /**
     * 开团人数（几人可开团）
     */
    @Schema(description = "开团人数", example = "2")
    @Min(value = 2, message = "开团人数至少为2人")
    private Integer groupSize;
}
