package com.community.group.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 秒杀商品VO
 * 用于返回秒杀商品信息给前端
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "秒杀商品信息")
public class SeckillProductVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 秒杀商品ID
     */
    @Schema(description = "秒杀商品ID")
    private Long id;

    /**
     * 关联商品ID
     */
    @Schema(description = "关联商品ID")
    private Long productId;

    /**
     * 商品名称
     */
    @Schema(description = "商品名称")
    private String productName;

    /**
     * 商品主图
     */
    @Schema(description = "商品主图")
    private String productImage;

    /**
     * 原价
     */
    @Schema(description = "原价")
    private BigDecimal originalPrice;

    /**
     * 秒杀价格
     */
    @Schema(description = "秒杀价格")
    private BigDecimal seckillPrice;

    /**
     * 秒杀库存
     */
    @Schema(description = "秒杀库存")
    private Integer seckillStock;

    /**
     * 已售数量
     */
    @Schema(description = "已售数量")
    private Integer soldCount;

    /**
     * 剩余库存
     */
    @Schema(description = "剩余库存")
    private Integer remainStock;

    /**
     * 每人限购数量
     */
    @Schema(description = "每人限购数量")
    private Integer limitCount;

    /**
     * 秒杀开始时间
     */
    @Schema(description = "秒杀开始时间")
    private LocalDateTime startTime;

    /**
     * 秒杀结束时间
     */
    @Schema(description = "秒杀结束时间")
    private LocalDateTime endTime;

    /**
     * 状态：0-未开始，1-进行中，2-已结束，3-已取消
     */
    @Schema(description = "状态")
    private Integer status;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述")
    private String statusDesc;

    /**
     * 活动标题
     */
    @Schema(description = "活动标题")
    private String title;

    /**
     * 活动描述
     */
    @Schema(description = "活动描述")
    private String description;

    /**
     * 折扣率
     */
    @Schema(description = "折扣率")
    private BigDecimal discountRate;
}
