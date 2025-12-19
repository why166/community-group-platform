package com.community.group.leader.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 佣金提现DTO
 * 用于接收佣金提现的请求参数
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "佣金提现参数")
public class CommissionWithdrawDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 团长ID
     */
    @Schema(description = "团长ID", required = true, example = "1")
    @NotNull(message = "团长ID不能为空")
    private Long leaderId;

    /**
     * 提现金额
     */
    @Schema(description = "提现金额", required = true, example = "100.00")
    @NotNull(message = "提现金额不能为空")
    @DecimalMin(value = "1.00", message = "提现金额最少为1元")
    private BigDecimal amount;
}
