package com.community.group.product.dto;

import com.community.group.common.dto.PageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品查询DTO
 * 用于接收商品列表查询的请求参数
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "商品查询参数")
public class ProductQueryDTO extends PageDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 商品名称（模糊查询）
     */
    @Schema(description = "商品名称", example = "苹果")
    private String name;

    /**
     * 商品分类ID
     */
    @Schema(description = "商品分类ID", example = "1")
    private Long categoryId;

    /**
     * 状态：0-下架，1-上架，2-预售
     */
    @Schema(description = "状态", example = "1")
    private Integer status;

    /**
     * 是否为秒杀商品
     */
    @Schema(description = "是否为秒杀商品", example = "0")
    private Integer isSeckill;

    /**
     * 最低价格
     */
    @Schema(description = "最低价格", example = "10.00")
    private java.math.BigDecimal minPrice;

    /**
     * 最高价格
     */
    @Schema(description = "最高价格", example = "100.00")
    private java.math.BigDecimal maxPrice;

    /**
     * 开团人数
     */
    @Schema(description = "开团人数", example = "2")
    private Integer groupSize;
}
