package com.community.group.groupbuy.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 创建拼团DTO
 * 用于接收创建拼团的请求参数
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "创建拼团参数")
public class GroupBuyCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID
     */
    @Schema(description = "商品ID", required = true, example = "1")
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    /**
     * 团长用户ID
     */
    @Schema(description = "团长用户ID", required = true, example = "1")
    @NotNull(message = "用户ID不能为空")
    private Long leaderUserId;

    /**
     * 社区ID
     */
    @Schema(description = "社区ID", required = true, example = "1")
    @NotNull(message = "社区ID不能为空")
    private Long communityId;

    /**
     * 成团人数
     */
    @Schema(description = "成团人数", required = true, example = "3")
    @NotNull(message = "成团人数不能为空")
    @Min(value = 2, message = "成团人数至少为2人")
    private Integer requiredCount;

    /**
     * 购买数量
     */
    @Schema(description = "购买数量", example = "1")
    @Min(value = 1, message = "购买数量至少为1")
    private Integer quantity = 1;

    /**
     * 拼团类型：1-普通拼团，2-老带新拼团，3-阶梯拼团
     */
    @Schema(description = "拼团类型", example = "1")
    private Integer type = 1;

    /**
     * 有效时长（小时）
     */
    @Schema(description = "有效时长（小时）", example = "24")
    private Integer validHours = 24;

    /**
     * 商品名称（前端传入）
     */
    @Schema(description = "商品名称", example = "新鲜红富士苹果")
    private String productName;

    /**
     * 商品图片
     */
    @Schema(description = "商品图片")
    private String productImage;

    /**
     * 团购价格
     */
    @Schema(description = "团购价格", example = "12.00")
    private java.math.BigDecimal groupPrice;

    /**
     * 团长昵称
     */
    @Schema(description = "团长昵称", example = "张三")
    private String leaderNickname;

    /**
     * 团长头像
     */
    @Schema(description = "团长头像")
    private String leaderAvatar;
}
