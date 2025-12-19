package com.community.group.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户登录请求DTO
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "用户登录请求")
public class UserLoginDTO {

    /**
     * 用户名/手机号
     */
    @Schema(description = "用户名或手机号", example = "admin")
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 密码
     */
    @Schema(description = "密码", example = "123456")
    @NotBlank(message = "密码不能为空")
    private String password;

    /**
     * 登录类型：1-用户名密码，2-手机号验证码
     */
    @Schema(description = "登录类型", example = "1")
    private Integer loginType = 1;

    /**
     * 验证码（手机号登录时使用）
     */
    @Schema(description = "验证码")
    private String verifyCode;
}
