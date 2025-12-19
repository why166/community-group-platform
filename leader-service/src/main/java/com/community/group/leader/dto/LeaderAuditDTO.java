package com.community.group.leader.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 团长审核DTO
 * 用于接收团长审核的请求参数
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "团长审核参数")
public class LeaderAuditDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 团长ID
     */
    @Schema(description = "团长ID", required = true, example = "1")
    @NotNull(message = "团长ID不能为空")
    private Long leaderId;

    /**
     * 审核状态：1-通过，2-拒绝
     */
    @Schema(description = "审核状态：1-通过，2-拒绝", required = true, example = "1")
    @NotNull(message = "审核状态不能为空")
    private Integer status;

    /**
     * 审核备注
     */
    @Schema(description = "审核备注", example = "资料齐全，审核通过")
    private String auditRemark;
}
