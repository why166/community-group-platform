package com.community.group.groupbuy.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 拼团VO
 * 用于返回拼团信息给前端
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "拼团信息")
public class GroupBuyVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 拼团ID
     */
    @Schema(description = "拼团ID")
    private Long id;

    /**
     * 拼团编号
     */
    @Schema(description = "拼团编号")
    private String groupNo;

    /**
     * 商品ID
     */
    @Schema(description = "商品ID")
    private Long productId;

    /**
     * 商品名称
     */
    @Schema(description = "商品名称")
    private String productName;

    /**
     * 商品图片
     */
    @Schema(description = "商品图片")
    private String productImage;

    /**
     * 团购价格
     */
    @Schema(description = "团购价格")
    private BigDecimal groupPrice;

    /**
     * 成团人数
     */
    @Schema(description = "成团人数")
    private Integer requiredCount;

    /**
     * 已参团人数
     */
    @Schema(description = "已参团人数")
    private Integer currentCount;

    /**
     * 还差人数
     */
    @Schema(description = "还差人数")
    private Integer remainCount;

    /**
     * 团长用户ID
     */
    @Schema(description = "团长用户ID")
    private Long leaderUserId;

    /**
     * 社区ID
     */
    @Schema(description = "社区ID")
    private Long communityId;

    /**
     * 社区名称
     */
    @Schema(description = "社区名称")
    private String communityName;

    /**
     * 过期时间
     */
    @Schema(description = "过期时间")
    private LocalDateTime expireTime;

    /**
     * 剩余时间（秒）
     */
    @Schema(description = "剩余时间（秒）")
    private Long remainSeconds;

    /**
     * 状态：0-拼团中，1-拼团成功，2-拼团失败，3-已取消
     */
    @Schema(description = "状态")
    private Integer status;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述")
    private String statusDesc;

    /**
     * 拼团类型
     */
    @Schema(description = "拼团类型")
    private Integer type;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 拼团成员列表
     */
    @Schema(description = "拼团成员列表")
    private List<GroupMemberVO> members;
}
