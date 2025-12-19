package com.community.group.leader.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;

/**
 * 团长入驻申请DTO
 * 用于接收团长入驻申请的请求参数
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "团长入驻申请参数")
public class LeaderApplyDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 团长姓名
     */
    @Schema(description = "团长姓名", required = true, example = "张三")
    @NotBlank(message = "团长姓名不能为空")
    private String name;

    /**
     * 手机号码
     */
    @Schema(description = "手机号码", required = true, example = "13800138000")
    @NotBlank(message = "手机号码不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号码格式不正确")
    private String phone;

    /**
     * 身份证号
     */
    @Schema(description = "身份证号", required = true, example = "110101199001011234")
    @NotBlank(message = "身份证号不能为空")
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$", 
             message = "身份证号格式不正确")
    private String idCard;

    /**
     * 头像URL
     */
    @Schema(description = "头像URL", example = "https://example.com/avatar.jpg")
    private String avatar;

    /**
     * 所属社区ID
     */
    @Schema(description = "所属社区ID", required = true, example = "1")
    private Long communityId;

    /**
     * 详细地址
     */
    @Schema(description = "详细地址", required = true, example = "XX小区XX栋XX单元")
    @NotBlank(message = "详细地址不能为空")
    private String address;

    /**
     * 银行卡号
     */
    @Schema(description = "银行卡号", example = "6222021234567890123")
    private String bankCard;

    /**
     * 开户银行
     */
    @Schema(description = "开户银行", example = "中国工商银行")
    private String bankName;

    /**
     * 开户人姓名
     */
    @Schema(description = "开户人姓名", example = "张三")
    private String bankAccountName;
}
