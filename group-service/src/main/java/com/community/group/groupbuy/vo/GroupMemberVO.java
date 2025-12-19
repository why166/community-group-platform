package com.community.group.groupbuy.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 拼团成员VO
 * 用于返回拼团成员信息给前端
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "拼团成员信息")
public class GroupMemberVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 成员ID
     */
    @Schema(description = "成员ID")
    private Long id;

    /**
     * 拼团ID
     */
    @Schema(description = "拼团ID")
    private Long groupId;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;

    /**
     * 用户昵称
     */
    @Schema(description = "用户昵称")
    private String nickname;

    /**
     * 用户头像
     */
    @Schema(description = "用户头像")
    private String avatar;

    /**
     * 购买数量
     */
    @Schema(description = "购买数量")
    private Integer quantity;

    /**
     * 支付金额
     */
    @Schema(description = "支付金额")
    private BigDecimal payAmount;

    /**
     * 是否为团长
     */
    @Schema(description = "是否为团长")
    private Integer isLeader;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer status;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述")
    private String statusDesc;

    /**
     * 加入时间
     */
    @Schema(description = "加入时间")
    private LocalDateTime createTime;
}
