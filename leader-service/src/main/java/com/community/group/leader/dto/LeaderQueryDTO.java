package com.community.group.leader.dto;

import com.community.group.common.dto.PageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 团长查询DTO
 * 用于接收团长列表查询的请求参数
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "团长查询参数")
public class LeaderQueryDTO extends PageDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 团长姓名（模糊查询）
     */
    @Schema(description = "团长姓名", example = "张三")
    private String name;

    /**
     * 手机号码
     */
    @Schema(description = "手机号码", example = "13800138000")
    private String phone;

    /**
     * 所属社区ID
     */
    @Schema(description = "所属社区ID", example = "1")
    private Long communityId;

    /**
     * 状态：0-待审核，1-审核通过，2-审核拒绝，3-已禁用
     */
    @Schema(description = "状态", example = "1")
    private Integer status;
}
