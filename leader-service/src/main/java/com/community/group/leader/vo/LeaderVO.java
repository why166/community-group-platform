package com.community.group.leader.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 团长VO
 * 用于返回团长信息给前端
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "团长信息")
public class LeaderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 团长ID
     */
    @Schema(description = "团长ID")
    private Long id;

    /**
     * 团长姓名
     */
    @Schema(description = "团长姓名")
    private String name;

    /**
     * 手机号码
     */
    @Schema(description = "手机号码")
    private String phone;

    /**
     * 身份证号（脱敏）
     */
    @Schema(description = "身份证号")
    private String idCard;

    /**
     * 头像URL
     */
    @Schema(description = "头像URL")
    private String avatar;

    /**
     * 所属社区ID
     */
    @Schema(description = "所属社区ID")
    private Long communityId;

    /**
     * 所属社区名称
     */
    @Schema(description = "所属社区名称")
    private String communityName;

    /**
     * 详细地址
     */
    @Schema(description = "详细地址")
    private String address;

    /**
     * 佣金比例（百分比）
     */
    @Schema(description = "佣金比例")
    private BigDecimal commissionRate;

    /**
     * 累计佣金
     */
    @Schema(description = "累计佣金")
    private BigDecimal totalCommission;

    /**
     * 可提现佣金
     */
    @Schema(description = "可提现佣金")
    private BigDecimal availableCommission;

    /**
     * 已提现佣金
     */
    @Schema(description = "已提现佣金")
    private BigDecimal withdrawnCommission;

    /**
     * 状态：0-待审核，1-审核通过，2-审核拒绝，3-已禁用
     */
    @Schema(description = "状态")
    private Integer status;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述")
    private String statusDesc;

    /**
     * 审核备注
     */
    @Schema(description = "审核备注")
    private String auditRemark;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
