package com.community.group.groupbuy.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 参与拼团DTO
 * 用于接收参与拼团的请求参数
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "参与拼团参数")
public class GroupBuyJoinDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 拼团ID
     */
    @Schema(description = "拼团ID", required = true, example = "1")
    @NotNull(message = "拼团ID不能为空")
    private Long groupId;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID", required = true, example = "1")
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 用户昵称
     */
    @Schema(description = "用户昵称", example = "张三")
    private String nickname;

    /**
     * 用户头像
     */
    @Schema(description = "用户头像", example = "https://example.com/avatar.jpg")
    private String avatar;

    /**
     * 购买数量
     */
    @Schema(description = "购买数量", example = "1")
    @Min(value = 1, message = "购买数量至少为1")
    private Integer quantity = 1;
}
