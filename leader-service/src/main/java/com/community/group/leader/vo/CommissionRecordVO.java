package com.community.group.leader.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 佣金记录VO
 * 用于返回佣金记录信息给前端
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "佣金记录信息")
public class CommissionRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录ID
     */
    @Schema(description = "记录ID")
    private Long id;

    /**
     * 团长ID
     */
    @Schema(description = "团长ID")
    private Long leaderId;

    /**
     * 团长姓名
     */
    @Schema(description = "团长姓名")
    private String leaderName;

    /**
     * 订单ID
     */
    @Schema(description = "订单ID")
    private Long orderId;

    /**
     * 订单金额
     */
    @Schema(description = "订单金额")
    private BigDecimal orderAmount;

    /**
     * 佣金比例
     */
    @Schema(description = "佣金比例")
    private BigDecimal commissionRate;

    /**
     * 佣金金额
     */
    @Schema(description = "佣金金额")
    private BigDecimal commissionAmount;

    /**
     * 类型：1-佣金收入，2-佣金提现
     */
    @Schema(description = "类型")
    private Integer type;

    /**
     * 类型描述
     */
    @Schema(description = "类型描述")
    private String typeDesc;

    /**
     * 状态：0-待结算，1-已结算，2-已提现，3-提现失败
     */
    @Schema(description = "状态")
    private Integer status;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述")
    private String statusDesc;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
