package com.community.group.product.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 秒杀商品DTO
 * 用于接收秒杀商品创建和更新的请求参数
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "秒杀商品参数")
public class SeckillProductDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 秒杀商品ID（更新时使用）
     */
    @Schema(description = "秒杀商品ID")
    private Long id;

    /**
     * 关联商品ID
     */
    @Schema(description = "关联商品ID", required = true, example = "1")
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    /**
     * 秒杀价格
     */
    @Schema(description = "秒杀价格", required = true, example = "5.00")
    @NotNull(message = "秒杀价格不能为空")
    @DecimalMin(value = "0.01", message = "秒杀价格必须大于0")
    private BigDecimal seckillPrice;

    /**
     * 秒杀库存
     */
    @Schema(description = "秒杀库存", required = true, example = "100")
    @NotNull(message = "秒杀库存不能为空")
    @Min(value = 1, message = "秒杀库存必须大于0")
    private Integer seckillStock;

    /**
     * 每人限购数量
     */
    @Schema(description = "每人限购数量", example = "2")
    private Integer limitCount;

    /**
     * 秒杀开始时间
     */
    @Schema(description = "秒杀开始时间", required = true)
    @NotNull(message = "秒杀开始时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 秒杀结束时间
     */
    @Schema(description = "秒杀结束时间", required = true)
    @NotNull(message = "秒杀结束时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /**
     * 活动标题
     */
    @Schema(description = "活动标题", example = "限时秒杀")
    private String title;

    /**
     * 活动描述
     */
    @Schema(description = "活动描述", example = "限时特惠，先到先得")
    private String description;
}
